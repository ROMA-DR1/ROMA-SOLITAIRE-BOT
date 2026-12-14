package com.romadr.solitaire;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Core rules for Klondike Solitaire with draw-three stock cycling.
 * This engine describes legal moves; it does not read or tap another app.
 */
public final class SolitaireEngine {
    public enum Suit { CLUBS, DIAMONDS, HEARTS, SPADES }

    public static final class Card {
        public final int rank; // Ace=1 ... King=13
        public final Suit suit;
        public final boolean faceUp;

        public Card(int rank, Suit suit, boolean faceUp) {
            if (rank < 1 || rank > 13 || suit == null) throw new IllegalArgumentException();
            this.rank = rank;
            this.suit = suit;
            this.faceUp = faceUp;
        }

        public boolean isRed() {
            return suit == Suit.HEARTS || suit == Suit.DIAMONDS;
        }
    }

    public static final class Move {
        public final String description;
        public final int sourcePile;
        public final int destinationPile;
        public final int cardIndex;

        Move(String description, int sourcePile, int destinationPile, int cardIndex) {
            this.description = description;
            this.sourcePile = sourcePile;
            this.destinationPile = destinationPile;
            this.cardIndex = cardIndex;
        }

        @Override public String toString() { return description; }
    }

    private SolitaireEngine() {}

    /** A face-up card may be placed on the opposite colour and next higher rank. */
    public static boolean canPlaceOnTableau(Card moving, Card target) {
        return moving != null && target != null && moving.faceUp && target.faceUp
                && moving.isRed() != target.isRed()
                && moving.rank == target.rank - 1;
    }

    /** Only an Ace starts a foundation; thereafter suit must match and rank increase by one. */
    public static boolean canPlaceOnFoundation(Card moving, Card top) {
        if (moving == null || !moving.faceUp) return false;
        if (top == null) return moving.rank == 1;
        return moving.suit == top.suit && moving.rank == top.rank + 1;
    }

    /** Draw-three stock rule: reveal up to three cards; recycle waste when stock is empty. */
    public static int drawThree(List<Card> stock, List<Card> waste) {
        if (stock == null || waste == null) throw new IllegalArgumentException();
        if (stock.isEmpty()) {
            if (waste.isEmpty()) return 0;
            Collections.reverse(waste);
            for (Card c : waste) stock.add(new Card(c.rank, c.suit, false));
            waste.clear();
            return 0;
        }
        int count = Math.min(3, stock.size());
        for (int i = 0; i < count; i++) {
            Card c = stock.remove(stock.size() - 1);
            waste.add(new Card(c.rank, c.suit, true));
        }
        return count;
    }

    /** Returns the legal placements for one face-up card against the supplied pile tops. */
    public static List<Move> findPlacements(Card moving, Card[] tableauTops, Card[] foundationTops) {
        List<Move> moves = new ArrayList<>();
        if (moving == null || !moving.faceUp) return moves;
        if (tableauTops != null) {
            for (int i = 0; i < tableauTops.length; i++) {
                Card top = tableauTops[i];
                if (top == null ? moving.rank == 13 : canPlaceOnTableau(moving, top)) {
                    moves.add(new Move("Move to tableau pile " + (i + 1), -1, i, 0));
                }
            }
        }
        if (foundationTops != null) {
            for (int i = 0; i < foundationTops.length; i++) {
                if (canPlaceOnFoundation(moving, foundationTops[i])) {
                    moves.add(new Move("Move to foundation " + (i + 1), -1, i, 0));
                }
            }
        }
        return moves;
    }
}
