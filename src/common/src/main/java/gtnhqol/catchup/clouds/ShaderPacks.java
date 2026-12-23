package gtnhqol.catchup.clouds;

import java.lang.reflect.Method;

/** A shader pack (through Iris or Oculus) draws its own sky; the clouds are then left alone. */
final class ShaderPacks {

    private static boolean looked;
    private static Object api;
    private static Method inUse;

    private ShaderPacks() {
    }

    static boolean inUse() {
        if (!looked) {
            looked = true;
            try {
                Class<?> type = Class.forName("net.irisshaders.iris.api.v0.IrisApi");
                api = type.getMethod("getInstance").invoke(null);
                inUse = type.getMethod("isShaderPackInUse");
            } catch (ReflectiveOperationException | LinkageError e) {
                // neither mod is installed
                api = null;
            }
        }
        if (api == null) return false;
        try {
            return (Boolean) inUse.invoke(api);
        } catch (ReflectiveOperationException e) {
            return false;
        }
    }
}
