package net.ramixin.visibletraders.mixins.client;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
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
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = MerchantScreen.class)
public abstract class MerchantScreenMixin extends AbstractContainerScreen<MerchantMenu> {

    public MerchantScreenMixin(MerchantMenu abstractContainerMenu, Inventory inventory, Component component) {
        super(abstractContainerMenu, inventory, component);
    }

    @Inject(method = "tradesChanged", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/inventory/MerchantMenu;getOffers()Lnet/minecraft/world/item/trading/MerchantOffers;"))
    private void combineOffersBeforeRender(CallbackInfo ci) {
        ClientMerchantMenuDuck duck = (ClientMerchantMenuDuck) this.menu;
        duck.visibleTraders$enableCombinedOffers();
    }

    @WrapOperation(method = "tradesChanged", at = @At(value = "NEW", target = "(Lnet/minecraft/client/gui/screens/inventory/MerchantScreen;Lnet/minecraft/world/item/trading/MerchantOffer;Lnet/minecraft/client/gui/components/Button$OnPress;)Lnet/minecraft/client/gui/screens/inventory/MerchantScreen$TradeOfferButton;"))
    private MerchantScreen.TradeOfferButton disableTradeButtonsThatAreLocked(MerchantScreen offer, MerchantOffer onPress, Button.OnPress press, Operation<MerchantScreen.TradeOfferButton> original, @Local(name = "i") int i) {
        MerchantScreen.TradeOfferButton button = original.call(offer, onPress, press);
        if(i >= menu.getOffers().size())
            button.active = false;
        return button;
    }

}
