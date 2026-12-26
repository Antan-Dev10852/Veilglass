package antan.veilglass.client;

import antan.veilglass.net.RevealPayload;
import antan.veilglass.net.Target;
import java.util.ArrayList;
import java.util.List;

public final class ClientState {
    public record Shown(Target target, int born, int expires) {
    }

    private static final List<Shown> SHOWN = new ArrayList<>();
    private static int ticks;
    private static int lastPacket;
    private static boolean catsEye;
    private static boolean scoping;
    private static int focalLevel;

    private ClientState() {
    }

    public static void accept(RevealPayload payload) {
        lastPacket = ticks;
        catsEye = payload.catsEye();
        focalLevel = payload.focalLevel();
        SHOWN.removeIf(shown -> shown.target().kind() != Target.Kind.ECHO);
        for (Target target : payload.targets()) {
            int life = target.kind() == Target.Kind.ECHO ? 16 : 24;
            SHOWN.add(new Shown(target, ticks, ticks + life));
        }
    }

    public static void tick(boolean isScoping) {
        ticks++;
        scoping = isScoping;
        SHOWN.removeIf(shown -> shown.expires() <= ticks
                || !scoping && shown.target().kind() != Target.Kind.MARK);
        if (!scoping || ticks - lastPacket > 24) {
            catsEye = false;
            focalLevel = 0;
        }
    }

    public static void reset() {
        SHOWN.clear();
        catsEye = false;
        scoping = false;
        focalLevel = 0;
    }

    public static List<Shown> shown() {
        return SHOWN;
    }

    public static int ticks() {
        return ticks;
    }

    public static boolean catsEye() {
        return catsEye;
    }

    public static int focalLevel() {
        return focalLevel;
    }
}
