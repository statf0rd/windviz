package com.windviz.simulation;

import com.windviz.geo.RegionModel;
import com.windviz.geo.WindFieldSource;

/**
 * Комплексный результат расчёта: геометрия района + поле ветра.
 */
public record SimulationResult(RegionModel region, WindField field, WindFieldSource source) {
}
