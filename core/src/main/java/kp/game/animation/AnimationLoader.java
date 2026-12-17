package kp.game.animation;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import java.util.EnumMap;
import kp.game.entity.Direction;

public class AnimationLoader {

    public static final int FRAME_WIDTH = 64;
    public static final int FRAME_HEIGHT = 64;

    public LoadedAnimation loadDirectional(String internalPath, float frameDuration) {
        Texture texture = new Texture(internalPath);
        TextureRegion[][] frames =
            TextureRegion.split(texture, FRAME_WIDTH, FRAME_HEIGHT);

        EnumMap<Direction, Animation<TextureRegion>> animations =
            new EnumMap<>(Direction.class);

        animations.put(
            Direction.DOWN,
            new Animation<>(frameDuration, frames[0]));

        animations.put(
            Direction.LEFT,
            new Animation<>(frameDuration, frames[1]));

        animations.put(
            Direction.RIGHT,
            new Animation<>(frameDuration, frames[2]));

        animations.put(
            Direction.UP,
            new Animation<>(frameDuration, frames[3]));

        return new LoadedAnimation(texture, animations);
    }

    public static class LoadedAnimation {
        private final Texture texture;
        private final EnumMap<Direction, Animation<TextureRegion>> animations;

        public LoadedAnimation(Texture texture, EnumMap<Direction, Animation<TextureRegion>> animations) {
            this.texture = texture;
            this.animations = animations;
        }

        public Texture getTexture() {
            return texture;
        }

        public EnumMap<Direction, Animation<TextureRegion>> getAnimations() {
            return animations;
        }
    }
}
