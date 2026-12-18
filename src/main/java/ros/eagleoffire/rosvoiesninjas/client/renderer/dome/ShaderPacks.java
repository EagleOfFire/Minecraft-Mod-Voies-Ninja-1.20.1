package ros.eagleoffire.rosvoiesninjas.client.renderer.dome;

import com.mojang.logging.LogUtils;
import net.minecraftforge.fml.ModList;
import org.slf4j.Logger;

import java.lang.reflect.Method;
import java.util.function.BooleanSupplier;

/** Whether a shader pack of Oculus draws the world: it replaces the shaders of the game, and leaves no place for ours. */
class ShaderPacks {
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final BooleanSupplier IN_USE = find();

    static boolean inUse() {
        return IN_USE.getAsBoolean();
    }

    /** Oculus is optional, so its API is found by name. If it changed, better a dome without shader than a broken one. */
    private static BooleanSupplier find() {
        if (!ModList.get().isLoaded("oculus")) return () -> false;
        try {
            Class<?> api = Class.forName("net.irisshaders.iris.api.v0.IrisApi");
            Object oculus = api.getMethod("getInstance").invoke(null);
            Method inUse = api.getMethod("isShaderPackInUse");
            return () -> {
                try {
                    return (boolean) inUse.invoke(oculus);
                } catch (ReflectiveOperationException e) {
                    throw new IllegalStateException(e);
                }
            };
        } catch (ReflectiveOperationException e) {
            LOGGER.error("This version of Oculus is not supported: the domes are always drawn without their shader", e);
            return () -> true;
        }
    }
}
