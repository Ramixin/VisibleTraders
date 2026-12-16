package net.ramixin.visibletraders.mixins.client;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.MerchantScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.MerchantMenu;
import net.minecraft.world.item.trading.MerchantOffer;
import net.ramixin.visibletraders.ducks.ClientMerchantMenuDuck;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(value = MerchantScreen.class)
public abstract class MerchantScreenMixin extends AbstractContainerScreen<MerchantMenu> {

    public MerchantScreenMixin(MerchantMenu abstractContainerMenu, Inventory inventory, Component component) {
        super(abstractContainerMenu, inventory, component);
    }

    @WrapMethod(method = "tradesChanged")
    private void buildButtonsFromCombinedOffers(Operation<Void> original) {
        ClientMerchantMenuDuck duck = ClientMerchantMenuDuck.of(this.menu);
        duck.visibleTraders$beginCombinedOffersScope();
        try {
            original.call();
        } finally {
            duck.visibleTraders$endCombinedOffersScope();
        }
    }

    @WrapOperation(method = "tradesChanged", at = @At(value = "NEW", target = "(Lnet/minecraft/client/gui/screens/inventory/MerchantScreen;Lnet/minecraft/world/item/trading/MerchantOffer;Lnet/minecraft/client/gui/components/Button$OnPress;)Lnet/minecraft/client/gui/screens/inventory/MerchantScreen$TradeOfferButton;"))
    private MerchantScreen.TradeOfferButton disableLockedButtons(MerchantScreen screen, MerchantOffer offer, Button.OnPress onPress, Operation<MerchantScreen.TradeOfferButton> original) {
        MerchantScreen.TradeOfferButton button = original.call(screen, offer, onPress);
        if (ClientMerchantMenuDuck.of(this.menu).visibleTraders$isLocked(offer)) button.active = false;
        return button;
    }
}
