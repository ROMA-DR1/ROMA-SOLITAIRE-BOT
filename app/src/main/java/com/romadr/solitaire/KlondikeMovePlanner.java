package com.romadr.solitaire;

import java.util.ArrayList;
import java.util.List;

/** Ranked legal move generator for a recognized Klondike Draw Three position. */
public final class KlondikeMovePlanner {
    public enum Type {
        WASTE_TO_FOUNDATION, WASTE_TO_TABLEAU,
        TABLEAU_TO_FOUNDATION, TABLEAU_SEQUENCE,
        DRAW_THREE, RECYCLE_WASTE
    }

    public static final class Move {
        public final Type type;
        public final int source, destination, sourceIndex, score;
        Move(Type type, int source, int destination, int sourceIndex, int score) {
            this.type = type; this.source = source; this.destination = destination;
            this.sourceIndex = sourceIndex; this.score = score;
        }
        @Override public String toString() {
            return type + " source=" + source + " destination=" + destination
                    + " index=" + sourceIndex + " score=" + score;
        }
    }

    public static List<Move> candidates(KlondikeGame game) {
        List<Move> moves = new ArrayList<>();
        KlondikeGame.Card waste = game.wasteTop();
        if (waste != null) {
            for (int f = 0; f < 4; f++)
                if (foundationLegal(waste, game.foundationTop(f)))
                    moves.add(new Move(Type.WASTE_TO_FOUNDATION, -1, f, -1, 100));
            for (int dst = 0; dst < 7; dst++)
                if (tableauLegal(waste, game.tableauTop(dst), game.tableau[dst].isEmpty()))
                    moves.add(new Move(Type.WASTE_TO_TABLEAU, -1, dst, -1, 65));
        }

        for (int src = 0; src < 7; src++) {
            List<KlondikeGame.Card> pile = game.tableau[src];
            if (pile.isEmpty()) continue;
            int firstFaceUp = pile.size() - 1;
            while (firstFaceUp > 0 && pile.get(firstFaceUp - 1).faceUp) firstFaceUp--;
            for (int index = firstFaceUp; index < pile.size(); index++) {
                KlondikeGame.Card moving = pile.get(index);
                for (int dst = 0; dst < 7; dst++) {
                    if (src == dst) continue;
                    boolean empty = game.tableau[dst].isEmpty();
                    if (tableauLegal(moving, game.tableauTop(dst), empty)) {
                        int score = 50;
                        if (index == firstFaceUp && firstFaceUp > 0) score += 35;
                        if (empty && moving.rank == 13) score += 5;
                        moves.add(new Move(Type.TABLEAU_SEQUENCE, src, dst, index, score));
                    }
                }
            }
            KlondikeGame.Card top = game.tableauTop(src);
            for (int f = 0; f < 4; f++)
                if (foundationLegal(top, game.foundationTop(f)))
                    moves.add(new Move(Type.TABLEAU_TO_FOUNDATION, src, f,
                            pile.size() - 1, 90));
        }

        if (!game.stock.isEmpty()) moves.add(new Move(Type.DRAW_THREE, -1, -1, -1, 20));
        else if (!game.waste.isEmpty()) moves.add(new Move(Type.RECYCLE_WASTE, -1, -1, -1, 10));
        moves.sort((a, b) -> Integer.compare(b.score, a.score));
        return moves;
    }

    public static Move bestMove(KlondikeGame game) {
        List<Move> moves = candidates(game);
        return moves.isEmpty() ? null : moves.get(0);
    }

    /** Applies a generated move to the in-memory state; returns false if stale/illegal. */
    public static boolean apply(KlondikeGame game, Move move) {
        if (game == null || move == null) return false;
        switch (move.type) {
            case WASTE_TO_FOUNDATION:
                return game.moveWasteToFoundation(move.destination);
            case WASTE_TO_TABLEAU:
                return game.moveWasteToTableau(move.destination);
            case TABLEAU_TO_FOUNDATION:
                return game.moveTableauToFoundation(move.source, move.destination);
            case TABLEAU_SEQUENCE:
                return game.moveTableauSequence(move.source, move.sourceIndex, move.destination);
            case DRAW_THREE:
            case RECYCLE_WASTE:
                return game.drawThree();
            default:
                return false;
        }
    }

    private static boolean tableauLegal(KlondikeGame.Card moving,
                                        KlondikeGame.Card target, boolean empty) {
        if (moving == null || !moving.faceUp) return false;
        if (empty) return moving.rank == 13;
        return target != null && target.faceUp && moving.isRed() != target.isRed()
                && moving.rank == target.rank - 1;
    }

    private static boolean foundationLegal(KlondikeGame.Card moving,
                                            KlondikeGame.Card top) {
        if (moving == null || !moving.faceUp) return false;
        return top == null ? moving.rank == 1
                : moving.suit == top.suit && moving.rank == top.rank + 1;
    }

    private KlondikeMovePlanner() {}
}
