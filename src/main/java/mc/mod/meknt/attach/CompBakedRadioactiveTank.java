package mc.mod.meknt.attach;

import mc.mod.meknt.base.RadioactiveTankTier;
import mc.mod.meknt.item.RadioactiveTankItem;
import mekanism.api.Action;
import mekanism.api.AutomationType;
import mekanism.api.annotations.NothingNullByDefault;
import mekanism.api.chemical.ChemicalStack;
import mekanism.api.chemical.attribute.ChemicalAttributeValidator;
import mekanism.api.functions.ConstantPredicates;
import mekanism.common.attachments.containers.ContainerType;
import mekanism.common.attachments.containers.chemical.AttachedChemicals;
import mekanism.common.attachments.containers.chemical.ComponentBackedChemicalTank;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

@NothingNullByDefault
public class CompBakedRadioactiveTank extends ComponentBackedChemicalTank {
   private final boolean isCreative;

   public static CompBakedRadioactiveTank create(ContainerType<?, ?, ?> ignored, ItemStack attachedTo, int tankIndex) {
      Item var4 = attachedTo.getItem();
      if (var4 instanceof RadioactiveTankItem item) {
         return new CompBakedRadioactiveTank(attachedTo, tankIndex, item.getTier());
      } else {
         throw new IllegalStateException("Attached to should always be a radioactive tank item");
      }
   }

   private CompBakedRadioactiveTank(ItemStack attachedTo, int tankIndex, RadioactiveTankTier tier) {
      super(attachedTo, tankIndex, ConstantPredicates.alwaysTrueBi(), ConstantPredicates.alwaysTrueBi(),
            ConstantPredicates.alwaysTrue(), tier::getOutput, tier::getStorage,
            tier == RadioactiveTankTier.CREATIVE ? ChemicalAttributeValidator.ALWAYS_ALLOW : null);
      this.isCreative = tier == RadioactiveTankTier.CREATIVE;
   }

   public ChemicalStack insert(ChemicalStack stack, Action action, AutomationType automationType) {
      return super.insert(stack, action.combine(!this.isCreative), automationType);
   }

   public ChemicalStack extract(AttachedChemicals attachedChemicals, ChemicalStack stored, long amount, Action action,
         AutomationType automationType) {
      return super.extract(attachedChemicals, stored, amount, action.combine(!this.isCreative), automationType);
   }

   public long setStackSize(AttachedChemicals attachedChemicals, ChemicalStack stored, long amount, Action action) {
      return super.setStackSize(attachedChemicals, stored, amount, action.combine(!this.isCreative));
   }
}
