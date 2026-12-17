package kp.game.animation;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import kp.game.entity.Direction;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;

public class AnimationManager {

    private final EnumMap<PlayerState,
        EnumMap<Direction, Animation<TextureRegion>>> animations;

    private final List<Texture> ownedTextures;

    public AnimationManager() {

        animations = new EnumMap<>(PlayerState.class);

        ownedTextures = new ArrayList<>();

    }

    public void register(PlayerState state,
                         AnimationLoader.LoadedAnimation loadedAnimation) {

        animations.put(state, loadedAnimation.getAnimations());

        ownedTextures.add(loadedAnimation.getTexture());

    }

    public Animation<TextureRegion> get(PlayerState state,
                                        Direction direction) {

        EnumMap<Direction, Animation<TextureRegion>> byDirection =
            animations.get(state);

        if (byDirection == null)
            return null;

        return byDirection.get(direction);

    }

    public TextureRegion getFrame(PlayerState state,
                                  Direction direction,
                                  float stateTime,
                                  boolean looping) {

        Animation<TextureRegion> animation =
            get(state, direction);

        if (animation == null)
            return null;

        return animation.getKeyFrame(stateTime, looping);

    }

    public boolean has(PlayerState state) {

        return animations.containsKey(state);

    }

    public boolean has(PlayerState state,
                       Direction direction) {

        EnumMap<Direction, Animation<TextureRegion>> map =
            animations.get(state);

        return map != null &&
            map.containsKey(direction);

    }

    public void dispose() {

        for (Texture texture : ownedTextures) {

            texture.dispose();

        }

        ownedTextures.clear();

    }

}
