package kp.game.constant;

public class GameConstants {

    public static final int SCREEN_WIDTH = 1280;
    public static final int SCREEN_HEIGHT = 720;
    public static final int ORIGINAL_TILE_SIZE = 32;
    public static final int SCALE = 1;

    public static final int TILE_SIZE = ORIGINAL_TILE_SIZE * SCALE;
    public static final int MAP_WIDTH = 64;
    public static final int MAP_HEIGHT = 64;

    public static final float WORLD_WIDTH = MAP_WIDTH*TILE_SIZE;
    public static final float WORLD_HEIGHT = MAP_HEIGHT*TILE_SIZE;

}
