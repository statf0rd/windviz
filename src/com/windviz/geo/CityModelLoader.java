package com.windviz.geo;

import com.windviz.geo.samples.SpbModelFactory;
import java.nio.file.Path;

/**
 * Загрузка 3D модели Санкт-Петербурга или её частей.
 * В дальнейшем здесь можно парсить OSM / CityJSON / DEM и т.п.
 */
public class CityModelLoader {

    public CityModelLoader() {
    }

    /**
     * Загрузить исходные геоданные города (здания, рельеф и т.п.).
     *
     * @param dataPath путь к каталогу или файлу с геоданными
     * @return объект с базовой 3D-моделью города (пока заглушка)
     */
    public CityModel loadCityModel(Path dataPath) {
        if (dataPath == null) {
            return SpbModelFactory.createSampleDowntownModel();
        }

        System.out.println("Loading city model from: " + dataPath);
        // Заглушка: пока возвращаем встроенную модель, чтобы приложение работало "из коробки"
        CityModel fallback = SpbModelFactory.createSampleDowntownModel();
        fallback.getBuildings().forEach(b -> {
            // можно будет заменить на реальные координаты/высоты
        });
        return fallback;
    }
}
