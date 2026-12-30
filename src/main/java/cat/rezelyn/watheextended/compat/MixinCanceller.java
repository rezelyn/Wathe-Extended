package cat.rezelyn.watheextended.compat;

import java.util.List;

public final class MixinCanceller implements com.bawnorton.mixinsquared.api.MixinCanceller {

    @Override
    public boolean shouldCancel(List<String> targets, String mixin) {
        return switch (mixin) {
            case "pro.fazeclan.river.stupid_express.mixin.role.avaricious.AvariciousGoldPayout",
                 "pro.fazeclan.river.stupid_express.mixin.role.avaricious.AvariciousTimer" -> true;

            default -> false;
        };
    }
}
