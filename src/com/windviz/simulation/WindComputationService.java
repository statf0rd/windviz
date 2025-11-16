package com.windviz.simulation;

import com.windviz.geo.RegionModel;
import com.windviz.geo.WindFieldSource;

/**
 * Обёртка над быстрым расчётом CFD/загрузкой готовых полей.
 */
public class WindComputationService {

    private final FastCfdModel fastCfdModel;

    public WindComputationService(FastCfdModel fastCfdModel) {
        this.fastCfdModel = fastCfdModel;
    }

    public SimulationResult computeRegionField(RegionModel region, WindFieldSource source) {
        WindField field = fastCfdModel.computeWindField(region, source);
        return new SimulationResult(region, field, source);
    }
}
