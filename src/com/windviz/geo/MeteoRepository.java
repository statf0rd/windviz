package com.windviz.geo;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

/**
 * Заглушка для каталога метеоданных: возвращает несколько готовых
 * сценариев ветра по станциям Петербурга.
 */
public class MeteoRepository {

    public static class WindPreset {
        private final MeteoStation station;
        private final double speed;
        private final double direction;
        private final Instant timestamp;

        public WindPreset(MeteoStation station, double speed, double direction, Instant timestamp) {
            this.station = station;
            this.speed = speed;
            this.direction = direction;
            this.timestamp = timestamp;
        }

        public MeteoStation getStation() {
            return station;
        }

        public double getSpeed() {
            return speed;
        }

        public double getDirection() {
            return direction;
        }

        public Instant getTimestamp() {
            return timestamp;
        }
    }

    public List<WindPreset> listPresets() {
        List<WindPreset> presets = new ArrayList<>();
        MeteoStation pulkovo = new MeteoStation("26063", "Пулково", 59.800, 30.268);
        MeteoStation lakhta = new MeteoStation("26064", "Лахта", 60.012, 30.206);
        MeteoStation petrograd = new MeteoStation("26065", "Петровский остров", 59.960, 30.290);

        presets.add(new WindPreset(petrograd, 6.5, 210, Instant.parse("2023-08-10T12:00:00Z")));
        presets.add(new WindPreset(pulkovo, 8.0, 180, Instant.parse("2023-08-10T12:00:00Z")));
        presets.add(new WindPreset(lakhta, 5.2, 250, Instant.parse("2023-08-10T12:00:00Z")));

        return presets;
    }
}
