package com.romadr.solitaire;

import java.util.ArrayList;
import java.util.List;

/** Rule engine for Klondike Solitaire with a three-card waste draw. */
public final class SolitaireSolver {
    public static final class Card {
        public final int rank; // Ace=1 ... King=13
        public final char suit; // H,D,C,S
        public final boolean faceUp;
        public Card(int rank, char suit, boolean faceUp) {
            this.rank = rank; this.suit = suit; this.faceUp = faceUp;
        }
        public boolean red() { return suit == 'H' || suit == 'D'; }
        @Override public String toString() { return rank + "" + suit; }
    }
    public static boolean canPlaceOnTableau(Card moving, Card target) {
        return moving != null && target != null && moving.faceUp && target.faceUp
            && moving.red() != target.red() && moving.rank == target.rank - 1;
    }
    public static boolean canPlaceOnFoundation(Card moving, Card top) {
        if (moving == null || !moving.faceUp) return false;
        if (top == null) return moving.rank == 1;
        return moving.suit == top.suit && moving.rank == top.rank + 1;
    }
    public static List<String> legalMoves(Card waste, Card[] tableauTops, Card[] foundationTops) {
        List<String> moves = new ArrayList<>();
        if (waste != null && waste.faceUp) {
            for (int i = 0; i < 4; i++)
                if (canPlaceOnFoundation(waste, foundationTops[i])) moves.add("WASTE_TO_FOUNDATION_" + i);
            for (int i = 0; i < 7; i++)
                if (tableauTops[i] == null ? waste.rank == 13 : canPlaceOnTableau(waste, tableauTops[i]))
                    moves.add("WASTE_TO_TABLEAU_" + i);
        }
        for (int col = 0; col < 7; col++) {
            Card card = tableauTops[col];
            if (card == null) continue;
            for (int f = 0; f < 4; f++)
                if (canPlaceOnFoundation(card, foundationTops[f])) moves.add("TABLEAU_" + col + "_TO_FOUNDATION_" + f);
            for (int dst = 0; dst < 7; dst++)
                if (dst != col && (tableauTops[dst] == null ? card.rank == 13 : canPlaceOnTableau(card, tableauTops[dst])))
                    moves.add("TABLEAU_" + col + "_TO_TABLEAU_" + dst);
        }
        return moves;
    }
    private SolitaireSolver() {}
}
