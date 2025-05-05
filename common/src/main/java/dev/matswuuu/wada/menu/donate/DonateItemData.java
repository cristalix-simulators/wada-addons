package dev.matswuuu.wada.menu.donate;

import lombok.Builder;
import lombok.Value;

import java.util.*;
import java.util.stream.Collectors;

@Builder
@Value
public class DonateItemData {

    @Builder.Default
    List<TagData> tags = new ArrayList<>();
    /**
     * URL или ResourceLocation
     */
    String image;
    String name;
    int price;
    ItemAmount amount;
//    @Builder.Default
//    Set<Option> options = EnumSet.noneOf(Option.class);
//
//    public enum Option {
//        GIFT
//    }

//    public static class DonateItemDataBuilder {
//
//        public DonateItemDataBuilder amount(int amount) {
//            return amount(Collections.singletonList(amount));
//        }
//
//        public DonateItemDataBuilder amount(List<Integer> amounts) {
//            return amount(new ItemAmount.DropDown(amounts));
//        }
//
//        public DonateItemDataBuilder amount(int minAmount, int maxAmount) {
//            return amount(new ItemAmount.Input(minAmount, maxAmount));
//        }
//
//        public DonateItemDataBuilder options(Option... options) {
//            return options(Arrays.stream(options).collect(Collectors.toSet()));
//        }
//
//    }

}
