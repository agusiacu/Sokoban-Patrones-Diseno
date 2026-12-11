package sokoban.model.terrain;

import sokoban.dto.TileData;
import sokoban.dto.TileType;

/** Agujero: se puede entrar, pero ninguna entidad movil que entra queda en juego. */
public class TerrenoVacio extends Terreno {

    @Override
    public boolean esTransitable() {
        return true;
    }

    @Override
    public boolean sostieneEntidades() {
        return false;
    }

    @Override
    public TileData toData() {
        return TileData.of(TileType.VOID);
    }
}
