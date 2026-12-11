package sokoban.model;

import java.nio.file.Path;
import java.util.List;

import sokoban.dto.BoxData;
import sokoban.dto.BoxType;
import sokoban.dto.EstadoPowerUp;
import sokoban.dto.EstadoVisualCajaFragil;
import sokoban.dto.GameSnapshot;
import sokoban.dto.GameStatus;
import sokoban.dto.TileType;
import sokoban.dto.TipoPowerUp;
import sokoban.level.CargaDeNivelException;
import sokoban.level.CargarNivelPorTxt;
import sokoban.level.factory.RegistroDeCreadores;
import sokoban.model.terrain.Terreno;

/**
 * Pruebas del TerrenoVacio ('V') con mapas aislados en memoria; no usa ni modifica los niveles reales.
 *
 * <pre>
 *   javac -encoding UTF-8 -d out $(find src test -name "*.java")
 *   java -cp out sokoban.model.PruebaTerrenoVacio
 * </pre>
 */
public class PruebaTerrenoVacio {

    private static final CargarNivelPorTxt CARGADOR = new CargarNivelPorTxt(Path.of("levels"));

    private static int pasaron = 0;
    private static int fallaron = 0;

    public static void main(String[] args) throws Exception {
        elRegistroReconoceElVacio();
        elJugadorCaeYPierde();
        unaCajaNormalCaeYElNivelSigue();
        sinCajasSuficientesElNivelEsIrresoluble();
        unaCajaFragilCaeSinRomperse();
        unaCajaLlaveCaeYNoAbreSuCerrojo();
        unaCajaDeslizadaPorElHieloCae();
        laSuperfuerzaDejaCaerUnaCaja();
        elJugadorCaeAlJalarConSuperfuerza();
        laCaidaPrevaleceSobreLaVictoria();

        System.out.printf("%n%d pruebas OK, %d fallidas%n", pasaron, fallaron);
        System.exit(fallaron == 0 ? 0 : 1);
    }

    static void elRegistroReconoceElVacio() throws Exception {
        RegistroDeCreadores registro = RegistroDeCreadores.porDefecto();
        Terreno vacio = registro.crearTerreno('V');
        verificar("1: 'V' crea un terreno VOID transitable que no sostiene entidades",
                vacio.toData().type() == TileType.VOID && vacio.esTransitable() && !vacio.sostieneEntidades()
                        && !vacio.esResbaladizo() && !vacio.esDestino());
        boolean existentesSostienen = true;
        for (char simbolo : " -.~a#A".toCharArray()) {
            existentesSostienen &= registro.crearTerreno(simbolo).sostieneEntidades();
        }
        verificar("13: los terrenos existentes siguen sosteniendo entidades", existentesSostienen);
        Game juego = iniciar("######", "#@V$.#", "######");
        verificar("1: el cargador ubica el vacío en el tablero",
                juego.snapshot().board().tileAt(1, 2).type() == TileType.VOID);
    }

    static void elJugadorCaeYPierde() throws Exception {
        Game juego = iniciar("######", "#@V$.#", "######");
        jugar(juego, "R");
        verificar("2: el jugador que entra al vacío pierde",
                juego.snapshot().status() == GameStatus.PLAYER_FELL && juego.snapshot().moves() == 1);
        jugar(juego, "LRr");
        verificar("10: tras caer no se aceptan más acciones",
                juego.snapshot().moves() == 1 && juego.snapshot().board().player().column() == 2);
        verificar("12: tras caer se puede deshacer", juego.snapshot().canUndo());
        juego.undo();
        verificar("12: deshacer vuelve a jugar desde la posición previa",
                juego.snapshot().status() == GameStatus.PLAYING && juego.snapshot().board().player().column() == 1
                        && juego.snapshot().moves() == 0);
    }

    static void unaCajaNormalCaeYElNivelSigue() throws Exception {
        Game juego = iniciar("#######", "#@$V$.#", "#######");
        jugar(juego, "R");
        List<BoxData> cajas = juego.snapshot().board().boxes();
        verificar("3/11: la caja empujada desaparece del modelo y del snapshot",
                cajas.size() == 1 && cajas.stream().noneMatch(c -> c.position().column() == 3));
        verificar("3: la celda sigue siendo vacío", juego.snapshot().board().tileAt(1, 3).type() == TileType.VOID);
        verificar("8: con cajas suficientes el nivel continúa", juego.snapshot().status() == GameStatus.PLAYING
                && juego.snapshot().pushes() == 1);
        juego.undo();
        verificar("12: deshacer recupera la caja caída",
                juego.snapshot().board().boxes().size() == 2 && posicionDeCaja(juego, 1, 2));
    }

    static void sinCajasSuficientesElNivelEsIrresoluble() throws Exception {
        Game juego = iniciar("######", "#@$V.#", "######");
        jugar(juego, "R");
        verificar("9: sin cajas suficientes el nivel es irresoluble (no derrota por caída)",
                juego.snapshot().status() == GameStatus.UNSOLVABLE && juego.snapshot().board().boxes().isEmpty());
    }

    static void unaCajaFragilCaeSinRomperse() throws Exception {
        Game juego = iniciar("#######", "#@3V$.#", "#######");
        jugar(juego, "R");
        verificar("4: la frágil cae y desaparece",
                juego.snapshot().board().boxes().stream().noneMatch(c -> c.type() == BoxType.FRAGILE)
                        && juego.snapshot().status() == GameStatus.PLAYING);
        juego.undo();
        BoxData fragil = juego.snapshot().board().boxes().stream().filter(c -> c.type() == BoxType.FRAGILE)
                .findFirst().orElse(null);
        verificar("4/12: deshacer restaura la frágil intacta con su resistencia", fragil != null
                && fragil.resistance() == 3 && fragil.estadoFragil() == EstadoVisualCajaFragil.INTACTA
                && fragil.position().column() == 2);
    }

    static void unaCajaLlaveCaeYNoAbreSuCerrojo() throws Exception {
        Game juego = iniciar("#########", "#@KV a  #", "#  $ A .#", "#########");
        jugar(juego, "R");
        verificar("5: la llave cae y desaparece",
                juego.snapshot().board().boxes().stream().noneMatch(c -> c.type() == BoxType.KEY));
        verificar("5: el cerrojo y su muro siguen cerrados",
                !juego.snapshot().board().tileAt(1, 5).open() && !juego.snapshot().board().tileAt(2, 5).open()
                        && juego.snapshot().status() == GameStatus.PLAYING);
    }

    static void unaCajaDeslizadaPorElHieloCae() throws Exception {
        Game juego = iniciar("#########", "#@$~~V$.#", "#########");
        jugar(juego, "R");
        List<BoxData> cajas = juego.snapshot().board().boxes();
        verificar("6: la caja se desliza por el hielo y cae al vacío",
                cajas.size() == 1 && cajas.get(0).position().column() == 6
                        && juego.snapshot().board().player().column() == 2
                        && juego.snapshot().status() == GameStatus.PLAYING);
    }

    static void laSuperfuerzaDejaCaerUnaCaja() throws Exception {
        Game juego = iniciar("########", "#@F$V$.#", "########");
        jugar(juego, "Rr");
        List<BoxData> cajas = juego.snapshot().board().boxes();
        verificar("7: al jalar con superfuerza la caja cae al vacío",
                cajas.size() == 1 && cajas.get(0).position().column() == 5
                        && juego.snapshot().pushes() == 0 && juego.snapshot().moves() == 2
                        && juego.snapshot().status() == GameStatus.PLAYING);
    }

    static void elJugadorCaeAlJalarConSuperfuerza() throws Exception {
        Game juego = iniciar("########", "#@FV  .#", "# $    #", "########");
        GameSnapshot inicial = juego.snapshot();
        jugar(juego, "R");
        verificar("7b: el jugador recoge la superfuerza", poder(juego, TipoPowerUp.SUPERFUERZA) != null);
        jugar(juego, "r");
        verificar("7b: el jugador que jala hacia el vacío cae",
                juego.snapshot().status() == GameStatus.PLAYER_FELL && posicionDeCaja(juego, 2, 3));
        jugar(juego, "Ll");
        verificar("7b: tras caer no se puede seguir jalando", juego.snapshot().moves() == 2);
        // Un deshacer retrocede hasta 5 movimientos (regla existente): aquí vuelve al inicio del nivel.
        juego.undo();
        GameSnapshot restaurado = juego.snapshot();
        verificar("7b/12: deshacer restaura tablero, power-up en el mapa y poderes activos",
                restaurado.status() == GameStatus.PLAYING && restaurado.moves() == 0
                        && restaurado.board().equals(inicial.board())
                        && restaurado.powerUpsEnMapa().equals(inicial.powerUpsEnMapa())
                        && restaurado.powerUpsActivos().equals(inicial.powerUpsActivos()));
    }

    static void laCaidaPrevaleceSobreLaVictoria() throws Exception {
        Game juego = iniciar("#######", "#@FV  #", "# $.  #", "#######");
        jugar(juego, "Rr");
        verificar("la caída prevalece aunque la caja jalada complete el nivel",
                juego.snapshot().status() == GameStatus.PLAYER_FELL && !juego.isLevelCompleted()
                        && posicionDeCaja(juego, 2, 3));
    }

    // ---------------------------------------------------------------- helpers

    private static Game iniciar(String... filas) throws CargaDeNivelException {
        Game juego = new Game();
        juego.startLevel(CARGADOR.cargarDesdeLineas(List.of(filas)), 1);
        return juego;
    }

    private static void jugar(Game juego, String jugadas) {
        for (char jugada : jugadas.toCharArray()) {
            switch (jugada) {
                case 'U' -> juego.move(Direction.UP);
                case 'D' -> juego.move(Direction.DOWN);
                case 'L' -> juego.move(Direction.LEFT);
                case 'R' -> juego.move(Direction.RIGHT);
                case 'u' -> juego.jalarCaja(Direction.UP);
                case 'd' -> juego.jalarCaja(Direction.DOWN);
                case 'l' -> juego.jalarCaja(Direction.LEFT);
                default -> juego.jalarCaja(Direction.RIGHT);
            }
        }
    }

    private static boolean posicionDeCaja(Game juego, int fila, int columna) {
        return juego.snapshot().board().boxes().stream()
                .anyMatch(c -> c.position().row() == fila && c.position().column() == columna);
    }

    private static EstadoPowerUp poder(Game juego, TipoPowerUp tipo) {
        return juego.snapshot().powerUpsActivos().stream().filter(e -> e.tipo() == tipo).findFirst().orElse(null);
    }

    private static void verificar(String descripcion, boolean condicion) {
        if (condicion) {
            pasaron++;
            System.out.println("  OK   " + descripcion);
        } else {
            fallaron++;
            System.out.println("  FALLA " + descripcion);
        }
    }
}
