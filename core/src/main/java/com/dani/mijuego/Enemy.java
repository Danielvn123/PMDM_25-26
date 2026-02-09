package com.dani.mijuego;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.math.Rectangle;

public class Enemy {

    public enum Type {
        AZUL, VERDE, MORADO
    }

    public Rectangle bounds;
    public Texture texture;
    public Type type;

    public Enemy(Texture tex, float x, float y, Type type) {
        this.texture = tex;
        this.type = type;
        this.bounds = new Rectangle(x, y, tex.getWidth(), tex.getHeight());
    }
}
