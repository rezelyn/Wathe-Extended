package cat.rezelyn.watheextended.compat;

import com.bawnorton.mixinsquared.adjuster.tools.AdjustableAnnotationNode;
import com.bawnorton.mixinsquared.adjuster.tools.type.MethodListAnnotationNode;
import com.bawnorton.mixinsquared.api.MixinAnnotationAdjuster;
import org.objectweb.asm.tree.MethodNode;

import java.util.List;
import java.util.Set;

public final class InstinctInputAdjuster implements MixinAnnotationAdjuster {

    private static final Set<String> INPUT_MIXINS = Set.of(
            "org.BsXinQin.kinswathe.client.mixin.roles.dreamer.DreamerInstinctMixin",
            "org.BsXinQin.kinswathe.client.mixin.roles.hacker.HackerInstinctMixin",
            "org.BsXinQin.kinswathe.client.mixin.roles.licensed_villain.LicensedVillainInstinctMixin",
            "org.agmas.noellesroles.client.mixin.InstinctMixin",
            "pro.fazeclan.river.stupid_express.client.mixin.role.arsonist.ArsonistInstinctMixin",
            "pro.fazeclan.river.stupid_express.client.mixin.role.thief.ThiefInstinctMixin");

    @Override
    public AdjustableAnnotationNode adjust(List<String> targets, String mixin, MethodNode handler, AdjustableAnnotationNode annotation) {
        if (INPUT_MIXINS.contains(mixin)
                && annotation instanceof MethodListAnnotationNode injector
                && (injector.getMethod().equals(List.of("isInstinctEnabled"))
                || injector.getMethod().equals(List.of("isInstinctEnabled()Z")))) {
            injector.set("order", 1100);
        }

        return annotation;
    }
}
