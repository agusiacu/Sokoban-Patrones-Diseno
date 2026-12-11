package sokoban.level.factory;

import sokoban.model.terrain.Terreno;
import sokoban.model.terrain.TerrenoVacio;

/**
 * Creador concreto de {@link TerrenoVacio} (agujero).
 *
 * <p>Símbolo reconocido: {@code V}.</p>
 */
public class CreadorTerrenoVacio implements CreadorTerreno {

    @Override
    public boolean reconoce(char simbolo) {
        return simbolo == 'V';
    }

    @Override
    public Terreno crear(char simbolo) {
        return new TerrenoVacio();
    }
}
