package dev.matswuuu.wada.menu.stacktower.data;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Accessors(chain = true)
public class StackTowerSettings {

    private String title = "Стэк";

    /**
     * Размер поля в клетках
     */
    private int width = 7;

    /**
     * Высота башни в рядах, доходит до 20
     */
    private int height = 12;

    /**
     * Стартовая длина движущегося сегмента (также максимум для бонуса за точность)
     */
    private int startLength = 3;

    /**
     * Точный спуск без срезанных клеток удлиняет сегмент на 1
     */
    private boolean perfectBonus = true;

    /**
     * Скорость сегмента: интервал между шагами сокращается с каждым рядом
     */
    private long startIntervalMs = 140L;
    private long minIntervalMs = 70L;
    private long intervalStepMs = 6L;

    /**
     * Цвет текста в шапке и статусных подписях
     */
    private int textColor = 0x776E65;

    /**
     * Цвета клеток: пустая клетка, поставленный блок и движущийся сегмент
     */
    private int emptyCellColor = 0xEEE4DA;
    private int blockColor = 0x42A5F5;
    private int activeBlockColor = 0xFFD54F;

}
