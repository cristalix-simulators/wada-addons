package dev.matswuuu.wada.menu.gamechess.logic;

import dev.matswuuu.wada.menu.gamechess.data.Move;
import dev.matswuuu.wada.menu.gamechess.data.Pieces;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Random;

public class ChessBot {

    private static final int MATE = 1_000_000;
    private static final int INF = 2_000_000;

    private static final Random RANDOM = new Random();

    private static final int[] MATERIAL = {0, 100, 320, 330, 500, 900, 0};

    private static final int[] PAWN_TABLE = {
            0, 0, 0, 0, 0, 0, 0, 0,
            50, 50, 50, 50, 50, 50, 50, 50,
            10, 10, 20, 30, 30, 20, 10, 10,
            5, 5, 10, 25, 25, 10, 5, 5,
            0, 0, 0, 20, 20, 0, 0, 0,
            5, -5, -10, 0, 0, -10, -5, 5,
            5, 10, 10, -20, -20, 10, 10, 5,
            0, 0, 0, 0, 0, 0, 0, 0
    };

    private static final int[] KNIGHT_TABLE = {
            -50, -40, -30, -30, -30, -30, -40, -50,
            -40, -20, 0, 0, 0, 0, -20, -40,
            -30, 0, 10, 15, 15, 10, 0, -30,
            -30, 5, 15, 20, 20, 15, 5, -30,
            -30, 0, 15, 20, 20, 15, 0, -30,
            -30, 5, 10, 15, 15, 10, 5, -30,
            -40, -20, 0, 5, 5, 0, -20, -40,
            -50, -40, -30, -30, -30, -30, -40, -50
    };

    private static final int[] BISHOP_TABLE = {
            -20, -10, -10, -10, -10, -10, -10, -20,
            -10, 0, 0, 0, 0, 0, 0, -10,
            -10, 0, 5, 10, 10, 5, 0, -10,
            -10, 5, 5, 10, 10, 5, 5, -10,
            -10, 0, 10, 10, 10, 10, 0, -10,
            -10, 10, 10, 10, 10, 10, 10, -10,
            -10, 5, 0, 0, 0, 0, 5, -10,
            -20, -10, -10, -10, -10, -10, -10, -20
    };

    private static final int[] ROOK_TABLE = {
            0, 0, 0, 0, 0, 0, 0, 0,
            5, 10, 10, 10, 10, 10, 10, 5,
            -5, 0, 0, 0, 0, 0, 0, -5,
            -5, 0, 0, 0, 0, 0, 0, -5,
            -5, 0, 0, 0, 0, 0, 0, -5,
            -5, 0, 0, 0, 0, 0, 0, -5,
            -5, 0, 0, 0, 0, 0, 0, -5,
            0, 0, 0, 5, 5, 0, 0, 0
    };

    private static final int[] QUEEN_TABLE = {
            -20, -10, -10, -5, -5, -10, -10, -20,
            -10, 0, 0, 0, 0, 0, 0, -10,
            -10, 0, 5, 5, 5, 5, 0, -10,
            -5, 0, 5, 5, 5, 5, 0, -5,
            0, 0, 5, 5, 5, 5, 0, -5,
            -10, 5, 5, 5, 5, 5, 0, -10,
            -10, 0, 5, 0, 0, 0, 0, -10,
            -20, -10, -10, -5, -5, -10, -10, -20
    };

    private static final int[] KING_TABLE = {
            -30, -40, -40, -50, -50, -40, -40, -30,
            -30, -40, -40, -50, -50, -40, -40, -30,
            -30, -40, -40, -50, -50, -40, -40, -30,
            -30, -40, -40, -50, -50, -40, -40, -30,
            -20, -30, -30, -40, -40, -30, -30, -20,
            -10, -20, -20, -20, -20, -20, -20, -10,
            20, 20, 0, 0, 0, 0, 20, 20,
            20, 30, 10, 0, 0, 10, 30, 20
    };

    private static final int[][] PIECE_TABLES = {
            null,
            PAWN_TABLE,
            KNIGHT_TABLE,
            BISHOP_TABLE,
            ROOK_TABLE,
            QUEEN_TABLE,
            KING_TABLE
    };

    private final ChessEngine engine;
    private final int depth;

    public ChessBot(ChessEngine engine, int depth) {
        this.engine = engine;
        this.depth = Math.max(1, Math.min(depth, 4));
    }

    public Move findBestMove() {
        List<Move> moves = engine.legalMoves();
        if (moves.isEmpty()) {
            return null;
        }

        Collections.shuffle(moves, RANDOM);
        sortByHeuristic(moves);

        Move best = null;
        int bestScore = -INF;
        int alpha = -INF;
        for (Move move : moves) {
            engine.applyMove(move);
            int score = -negamax(depth - 1, -INF, -alpha, 1);
            engine.undoMove();
            if (score > bestScore) {
                bestScore = score;
                best = move;
            }
            if (score > alpha) {
                alpha = score;
            }
        }
        return best;
    }

    private int negamax(int depth, int alpha, int beta, int ply) {
        if (depth == 0) {
            return quiescence(alpha, beta, 4);
        }

        int side = engine.sideToMove();
        List<Move> moves = engine.legalMoves(side);
        if (moves.isEmpty()) {
            return engine.inCheck(side) ? -(MATE - ply) : 0;
        }

        sortByHeuristic(moves);

        int best = -INF;
        for (Move move : moves) {
            engine.applyMove(move);
            int score = -negamax(depth - 1, -beta, -alpha, ply + 1);
            engine.undoMove();
            if (score > best) {
                best = score;
            }
            if (best > alpha) {
                alpha = best;
            }
            if (alpha >= beta) {
                break;
            }
        }
        return best;
    }

    private int quiescence(int alpha, int beta, int qdepth) {
        int standPat = evaluate();
        if (standPat >= beta) {
            return beta;
        }
        if (standPat > alpha) {
            alpha = standPat;
        }
        if (qdepth <= 0) {
            return alpha;
        }

        List<Move> captures = new ArrayList<Move>();
        for (Move move : engine.legalMoves()) {
            if (move.isEnPassant() || engine.getBoard()[move.getTo()] != Pieces.EMPTY || move.getPromotion() != 0) {
                captures.add(move);
            }
        }
        sortByHeuristic(captures);

        for (Move move : captures) {
            engine.applyMove(move);
            int score = -quiescence(-beta, -alpha, qdepth - 1);
            engine.undoMove();
            if (score >= beta) {
                return beta;
            }
            if (score > alpha) {
                alpha = score;
            }
        }
        return alpha;
    }

    private int evaluate() {
        int[] board = engine.getBoard();
        int score = 0;
        for (int s = 0; s < 64; s++) {
            int piece = board[s];
            if (piece == Pieces.EMPTY) continue;
            int type = Pieces.typeOf(piece);
            int color = Pieces.colorOf(piece);
            int value = MATERIAL[type] + PIECE_TABLES[type][color == Pieces.WHITE ? s : s ^ 56];
            score += color == Pieces.WHITE ? value : -value;
        }
        return engine.sideToMove() == Pieces.WHITE ? score : -score;
    }

    private void sortByHeuristic(List<Move> moves) {
        int[] board = engine.getBoard();
        Collections.sort(moves, new Comparator<Move>() {

            @Override
            public int compare(Move a, Move b) {
                return moveScore(b, board) - moveScore(a, board);
            }

        });
    }

    private static int moveScore(Move move, int[] board) {
        int victim = board[move.getTo()];
        int score = 0;
        if (victim != Pieces.EMPTY) {
            score = MATERIAL[Pieces.typeOf(victim)] * 10 - MATERIAL[Pieces.typeOf(board[move.getFrom()])];
        }
        if (move.getPromotion() != 0) {
            score += MATERIAL[move.getPromotion()];
        }
        return score;
    }

}
