package com.dani.mijuego;

import com.badlogic.gdx.assets.AssetManager;
import com.badlogic.gdx.graphics.Texture;

public class Assets {

    public AssetManager manager = new AssetManager();

    // FONDOS
    public static final String FONDO_TRABAJO    = "fondos/fondotrabajo.png";
    public static final String RUINAS           = "fondos/ruinas.png";
    public static final String FONDO_ROSA       = "fondos/fondorosa.png";
    public static final String FONDO_AZUL       = "fondos/fondoazul.png";
    public static final String FONDO_AZULOSCURO = "fondos/fondoazuloscuro.png";

    // MENU
    public static final String MENU = "menus/menu.png";

    // PLATAFORMAS
    public static final String PLAT_RUINAS  = "plataformas/plataformaruinas.png";
    public static final String PLAT_MEDIA   = "plataformas/plataformamedia.png";
    public static final String PLAT_MODERNA = "plataformas/plataformamoderna.png";
    public static final String PLAT_ROTA = "plataformas/Plataformarota.png";

    // PERSONAJE
    public static final String PLAYER_IDLE = "personaje/personaje.png";
    public static final String PLAYER_IZQ  = "personaje/personajeizquierda.png";
    public static final String PLAYER_DER  = "personaje/personajederecha.png";

    // BICHOS
    public static final String BICHOAZUL = "bichos/BichoAzul.png";
    public static final String BICHOVERDE = "bichos/BichoVerde.png";
    public static final String BICHOLILA = "bichos/BichoLila.png";

    // BOTON PAUSA
    public static final String BTN_PAUSE = "pause.png";

    // SCORE
    public static final String SCORE_IMG = "score.png";

    // GAMEOVER
    public static final String GAMEOVER = "gameover.png";


    public void load() {

        // FONDOS
        manager.load(FONDO_TRABAJO, Texture.class);
        manager.load(RUINAS, Texture.class);
        manager.load(FONDO_ROSA, Texture.class);
        manager.load(FONDO_AZUL, Texture.class);
        manager.load(FONDO_AZULOSCURO, Texture.class);

        // MENU
        manager.load(MENU, Texture.class);

        // PLATAFORMAS
        manager.load(PLAT_RUINAS, Texture.class);
        manager.load(PLAT_MEDIA, Texture.class);
        manager.load(PLAT_MODERNA, Texture.class);
        manager.load(PLAT_ROTA, Texture.class);

        // PERSONAJE
        manager.load(PLAYER_IDLE, Texture.class);
        manager.load(PLAYER_IZQ, Texture.class);
        manager.load(PLAYER_DER, Texture.class);

        // BICHOS
        manager.load(BICHOAZUL, Texture.class);
        manager.load(BICHOLILA, Texture.class);
        manager.load(BICHOVERDE, Texture.class);


        // BOTON PAUSA
        manager.load(BTN_PAUSE, Texture.class);

        // SCORE
        manager.load(SCORE_IMG, Texture.class);

        // GAMEOVER
        manager.load(GAMEOVER, Texture.class);

        //
        manager.finishLoading();
    }

    public Texture get(String name, Class<Texture> textureClass) {
        return manager.get(name, Texture.class);
    }

    public void dispose() {
        manager.dispose();
    }
}
