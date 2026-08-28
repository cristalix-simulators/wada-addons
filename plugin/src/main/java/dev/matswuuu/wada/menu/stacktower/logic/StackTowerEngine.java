package dev.matswuuu.wada.menu.stacktower.logic;

import dev.matswuuu.wada.menu.stacktower.data.StackTowerSettings;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Серверная логика стэка: сегмент движется по ряду, игрок останавливает его,
 * выжившая часть ряда становится частью башни
 */
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE)
public class StackTowerEngine {

    private static final Random RANDOM = new Random();

    final int width;
    final int height;
    final int startLength;
    final boolean perfectBonus;
    final long intervalStepMs;
    final long minIntervalMs;

    @NonFinal
    long intervalMs;
    @NonFinal
    int segmentX;
    @NonFinal
    int segmentLength;
    @NonFinal
    int row;
    @NonFinal
    int score;
    @NonFinal
    int direction = 1;
    @NonFinal
    boolean gameOver;
    @NonFinal
    boolean won;

    /**
     * Поставленные ряды снизу вверх: {x, длина}
     */
    @NonFinal
    List<int[]> rows = new ArrayList<>();

    public StackTowerEngine(StackTowerSettings settings) {
        this.width = Math.max(5, settings.getWidth());
        this.height = Math.max(8, Math.min(settings.getHeight(), 20));
        this.startLength = Math.max(1, Math.min(settings.getStartLength(), width));
        this.perfectBonus = settings.isPerfectBonus();
        this.intervalMs = Math.max(settings.getStartIntervalMs(), 30L);
        this.minIntervalMs = Math.max(settings.getMinIntervalMs(), 1L);
        this.intervalStepMs = Math.max(settings.getIntervalStepMs(), 0L);
        this.segmentLength = startLength;
        this.segmentX = RANDOM.nextInt(width - startLength + 1);
    }

    /**
     * Шаг движения сегмента в текущем ряду с отскоком от стен
     */
    public void tick() {
        if (gameOver) {
            return;
        }

        int maxOffset = width - segmentLength;
        int next = segmentX + direction;
        if (next < 0 || next > maxOffset) {
            direction = -direction;
            next = segmentX + direction;
        }
        segmentX = next;
    }

    /**
     * Останавливает сегмент: выжившая часть - пересечение с рядом ниже.
     * Полное совпадение при включенном бонусе удлиняет сегмент на 1.
     * Промах заканчивает игру, верхний ряд - выигрывает
     */
    public void stop() {
        if (gameOver) {
            return;
        }

        int keptLength;
        if (row == 0) {
            keptLength = segmentLength;
        } else {
            int[] below = rows.get(rows.size() - 1);
            int overlapStart = Math.max(below[0], segmentX);
            int overlapEnd = Math.min(below[0] + below[1], segmentX + segmentLength);
            keptLength = overlapEnd - overlapStart;

            if (keptLength <= 0) {
                gameOver = true;
                return;
            }

            // Точный спуск без срезанных клеток - бонус к длине
            if (perfectBonus && keptLength == segmentLength && segmentLength < startLength) {
                keptLength++;
            }

            segmentX = overlapStart;
        }

        rows.add(new int[]{segmentX, keptLength});
        segmentLength = keptLength;
        score++;

        intervalMs = Math.max(intervalMs - intervalStepMs, minIntervalMs);

        row++;
        if (row >= height) {
            won = true;
            gameOver = true;
            return;
        }

        // Новый ряд начинается со стороны, где больше места для маневра
        direction = segmentX > (width - segmentLength) / 2 ? -1 : 1;
        if (direction < 0) {
            segmentX = width - segmentLength;
        } else if (segmentX + segmentLength > width) {
            segmentX = width - segmentLength;
        }
    }

}
