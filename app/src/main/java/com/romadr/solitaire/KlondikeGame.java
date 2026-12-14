package com.romadr.solitaire;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Play-state and move rules for Klondike Draw Three.
 * Screen recognition and Accessibility click mapping are separate layers.
 */
public final class KlondikeGame {
    public static final class Card {
        public final int rank; // Ace=1 ... King=13
        public final char suit; // H,D,C,S
        public boolean faceUp;

        public Card(int rank, char suit, boolean faceUp) {
            if (rank < 1 || rank > 13 || "HDCS".indexOf(suit) < 0)
                throw new IllegalArgumentException("Invalid card");
            this.rank = rank;
            this.suit = suit;
            this.faceUp = faceUp;
        }
        public boolean isRed() { return suit == 'H' || suit == 'D'; }
        @Override public String toString() { return rank + "" + suit + (faceUp ? "+" : "-"); }
    }

    public final List<Card>[] tableau;
    public final List<Card>[] foundations;
    public final List<Card> stock = new ArrayList<>();
    public final List<Card> waste = new ArrayList<>();
    private int stockCursor = 0;

    @SuppressWarnings("unchecked")
    public KlondikeGame() {
        tableau = new List[7];
        foundations = new List[4];
        for (int i = 0; i < tableau.length; i++) tableau[i] = new ArrayList<>();
        for (int i = 0; i < foundations.length; i++) foundations[i] = new ArrayList<>();
    }

    public static KlondikeGame newShuffledGame() {
        KlondikeGame game = new KlondikeGame();
        List<Card> deck = new ArrayList<>();
        for (char suit : new char[]{'H','D','C','S'})
            for (int rank = 1; rank <= 13; rank++) deck.add(new Card(rank, suit, false));
        Collections.shuffle(deck);
        int index = 0;
        for (int col = 0; col < 7; col++) {
            for (int row = 0; row <= col; row++) {
                Card c = deck.get(index++);
                c.faceUp = row == col;
                game.tableau[col].add(c);
            }
        }
        while (index < deck.size()) game.stock.add(deck.get(index++));
        return game;
    }

    public Card wasteTop() {
        return waste.isEmpty() ? null : waste.get(waste.size() - 1);
    }
    public Card tableauTop(int column) {
        List<Card> pile = tableau[column];
        return pile.isEmpty() ? null : pile.get(pile.size() - 1);
    }
    public Card foundationTop(int pile) {
        List<Card> cards = foundations[pile];
        return cards.isEmpty() ? null : cards.get(cards.size() - 1);
    }

    /** Draw up to three cards. When stock is exhausted, recycle waste in draw order. */
    public boolean drawThree() {
        if (!stock.isEmpty()) {
            int count = Math.min(3, stock.size());
            for (int i = 0; i < count; i++) {
                Card c = stock.remove(stock.size() - 1);
                c.faceUp = true;
                waste.add(c);
            }
            return true;
        }
        if (waste.isEmpty()) return false;
        for (int i = waste.size() - 1; i >= 0; i--) {
            Card c = waste.get(i);
            c.faceUp = false;
            stock.add(c);
        }
        waste.clear();
        return true;
    }

    public boolean moveWasteToTableau(int destination) {
        Card c = wasteTop();
        if (c == null || !canMoveToTableau(c, tableauTop(destination), tableau[destination].isEmpty()))
            return false;
        waste.remove(waste.size() - 1);
        tableau[destination].add(c);
        return true;
    }

    public boolean moveWasteToFoundation(int foundation) {
        Card c = wasteTop();
        if (c == null || !canMoveToFoundation(c, foundationTop(foundation))) return false;
        waste.remove(waste.size() - 1);
        foundations[foundation].add(c);
        return true;
    }

    public boolean moveTableauToFoundation(int source, int foundation) {
        List<Card> from = tableau[source];
        if (from.isEmpty()) return false;
        Card c = from.get(from.size() - 1);
        if (!canMoveToFoundation(c, foundationTop(foundation))) return false;
        from.remove(from.size() - 1);
        foundations[foundation].add(c);
        revealTop(from);
        return true;
    }

    /** Move a face-up suffix beginning at sourceIndex onto another tableau pile. */
    public boolean moveTableauSequence(int source, int sourceIndex, int destination) {
        if (source == destination || sourceIndex < 0 || sourceIndex >= tableau[source].size())
            return false;
        List<Card> from = tableau[source];
        List<Card> to = tableau[destination];
        Card first = from.get(sourceIndex);
        if (!first.faceUp || !canMoveToTableau(first, tableauTop(destination), to.isEmpty()))
            return false;
        for (int i = sourceIndex; i < from.size(); i++)
            if (!from.get(i).faceUp) return false;
        List<Card> moving = new ArrayList<>(from.subList(sourceIndex, from.size()));
        from.subList(sourceIndex, from.size()).clear();
        to.addAll(moving);
        revealTop(from);
        return true;
    }

    private static boolean canMoveToTableau(Card moving, Card target, boolean empty) {
        if (moving == null || !moving.faceUp) return false;
        if (empty) return moving.rank == 13;
        return target != null && target.faceUp && moving.isRed() != target.isRed()
                && moving.rank == target.rank - 1;
    }

    private static boolean canMoveToFoundation(Card moving, Card top) {
        if (moving == null || !moving.faceUp) return false;
        if (top == null) return moving.rank == 1;
        return moving.suit == top.suit && moving.rank == top.rank + 1;
    }

    private static void revealTop(List<Card> pile) {
        if (!pile.isEmpty()) pile.get(pile.size() - 1).faceUp = true;
    }

    public boolean isWon() {
        int total = 0;
        for (List<Card> pile : foundations) total += pile.size();
        return total == 52;
    }

    public int cardsRemainingInStock() { return stock.size(); }
    public int cardsInWaste() { return waste.size(); }
}
