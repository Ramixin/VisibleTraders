package net.ramixin.visibletraders.mixins.client;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.world.inventory.MerchantMenu;
import net.minecraft.world.item.trading.MerchantOffer;
import net.minecraft.world.item.trading.MerchantOffers;
import net.ramixin.visibletraders.ducks.ClientMerchantMenuDuck;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;

import java.util.Optional;

@Mixin(MerchantMenu.class)
public abstract class MerchantMenuMixin implements ClientMerchantMenuDuck {

    @Shadow
    private Runnable onTradesChanged;

    @Unique
    private MerchantOffers lockedOffers = null;

    @Unique
    private int combinedOffersScopeDepth = 0;

    @Override
    public void visibleTraders$setLockedTradeOffers(Optional<MerchantOffers> maybeOffers) {
        lockedOffers = maybeOffers.orElse(null);
        // payload arrives after setOffers, so make the screen rebuild its buttons
        if (onTradesChanged != null) onTradesChanged.run();
    }

    @Override
    public void visibleTraders$beginCombinedOffersScope() {
        combinedOffersScopeDepth++;
    }

    @Override
    public void visibleTraders$endCombinedOffersScope() {
        combinedOffersScopeDepth = Math.max(0, combinedOffersScopeDepth - 1);
    }

    @Override
    public boolean visibleTraders$isLocked(MerchantOffer offer) {
        if (lockedOffers == null) return false;
        for (MerchantOffer o : lockedOffers) if (o == offer) return true;
        return false;
    }

    @WrapMethod(method = "getOffers")
    private MerchantOffers useCombinedOffersIfEnabled(Operation<MerchantOffers> original) {
        MerchantOffers real = original.call();
        if (combinedOffersScopeDepth > 0 && lockedOffers != null) {
            MerchantOffers combined = new MerchantOffers();
            combined.addAll(real);
            combined.addAll(lockedOffers);
            return combined;
        }
        return real;
    }
}
