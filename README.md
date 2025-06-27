# WADA-Addons

Готовые визуальные решения

## Getting started

```kotlin
repositories {
    mavenCentral()
    maven("https://repo.c7x.dev/repository/maven-public/") {
        credentials {
            username = System.getenv("CRISTALIX_REPO_USER")
            password = System.getenv("CRISTALIX_REPO_PASSWORD")
        }
    }
}

dependencies {
    implementation("dev.matswuuu.wada:addons:0.0.11") // Актуальную версию смотрите в репозитории
}

```

### Инициализация в плагине
```java
var plugin = ... // Ваш плагин
var wada = new Wada(plugin);
WadaAddons.initialize(wada);
```

## DonateMenu

![](/assets/donate/donate-menu-full.png)
![](/assets/donate/donate-menu-medium.png)
![](/assets/donate/donate-menu-small.png)
![](/assets/donate/item.png)

### Базовое использование
```java
var donateSettings = new DonateSettings(); // Класс с настройками меню

var donateMenu = WadaAddons.get().getMenuManager().getDonateMenu(); // Модуль для управления донат меню

// Пример получения данных игрока
donateMenu.setBalanceProvider(playerId ->
        IInvoiceService.get().getBalanceData(playerId).thenApply(balance -> {
            // Баланс игрока
            var balanceMap = new HashMap<String, Integer>();
            balanceMap.put(Currency.CRYSTALS.getKey(), balance.getCrystals()); // Кристалики
            balanceMap.put(Currency.COINS.getKey(), balance.getCoins()); // Бонусы
            balanceMap.put(customCurrency.getKey(), RandomUtils.nextInt(0, 10_000)); // Кастомная валюта
            
            // Список вещей, которые покупаются один раз
            // Храните и получайте удобным вам способом
            var purchasedItems = ...; 
            return new BalanceData(balanceMap, purchasedItems);
        }));

// Открываем меню игроку (-ам)
var players = ...
donateMenu.open(players);

// Обрабатываем покупку через PlayerDonateEvent
```

### Различные валюты
```java
var customCurrency = new Currency()
                .setEmoji("\uE040")
                .setKey("gold")
                .setTooltip("custom");

// При использовании Currency.DONATE возвращайте в BalanceProvider мапу
// с ключами Currency.CRYSTALS.getKey() и Currency.COINS.getKey(),
// потому что они суммируются
var donateSettings = new DonateSettings()
        .setCurrencies(Currency.CRYSTALS, Currency.CRYSTALS, customCurrency);

// Устанавливаем различные цены для предмета в разных валютах
// У игрока будет возможность выбрать необходимую
var kingSpecialItem = new DonateItemData();
kingSpecialItem.setStaticPrice(Currency.DONATE.getKey(), 999)
        .setStaticPrice("gold", 1_399);

// Цены, которые зависят от количества выбранного предмета
var queenSpecialItem = new DonateItemData();
queenSpecialItem.setDynamicPrice(Currency.DONATE.getKey(), 1, 111)
        .setDynamicPrice(Currency.DONATE.getKey(), 2, 200)
        .setDynamicPrice("gold", 1, 222)
        .setDynamicPrice("gold", 2, 300);
```

### Теги
```java
// Теги можно вешать на предметы (DonateItemData#setTags) и баннера (BannerData#setTags)
var discountTagData = new TagData("\uE38C", "Скидки");
var limitTagData = new TagData("\uE3F8", "Лимитированное");
var temporalTagData = new TagData("\uE0C7", "Временное");
```

### Выбор количества товара

```java
// Будет использован Input (Enginex) для выбора количества товара.
// В данном случае, игрок сможет выбрать от 5 до 10 ед.
var item = new DonateItemData()
        .setAmount(new InputItemAmount(5, 10));

// Будет использован DropDownList (Enginex) для выбора количества товара.
// Игрок сможет выбрать только указанные числа
var item = new DonateItemData()
        .setAmount(new DropDownItemAmount(Arrays.asList(1, 2, 3, 4)));
```

### Категории
```java
var categories = Arrays.asList(
    new DonateCategoryData()
            .setName("Популярное")
            .setItems(items),
    new DonateCategoryData()
            .setName("Подписки")
            .setItems(kingItem, queenItem)
// Дальше в настройках устанавливаем их DonateSettings#setCategories
);
```

### Баннеры
Необязательны к использованию. Если их не указать, то меню подстроится под это
```java
// Большие баннеры
var firstBanner = new BannerData()
        .setImage("https://storage.c7x.dev/matswuuu/beeswarm/v2.0.2/resources/textures/world/gate_20-world-preview.png")
        .setType("¨ffca42Новая коллекция")
        .setTitle("¨4a8cecПробуждение пасхального яйца")
        .setDescription("Почувствуйте себя настоящим героем и защитником этого прекрасного праздника с великолепным набором!")
        .setTags(Arrays.asList(discountTagData, limitTagData, temporalTagData))
        .setClickAction(BannerData.ClickAction.OPEN_CATEGORY) // Открывает категорию при клике
        .setClickValue(1); // Индекс категории
var secondBanner = new BannerData()
        .setImage("https://storage.c7x.dev/matswuuu/beeswarm/v2.0.2/resources/textures/world/gate_30-world-preview.png")
        .setType("¨ffca42Вторая новая коллекция")
        .setTitle("¨4a8cecВторое пробуждение пасхального яйца")
        .setDescription("Почувствуйте себя дважды настоящим героем и защитником этого прекрасного праздника с великолепным набором!")
        .setTags(Arrays.asList(limitTagData, temporalTagData))
        .setClickAction(BannerData.ClickAction.OPEN_ITEM) // Открывает предмет
        .setClickValue("king-subscription"); // ID предмета

// Маленькие баннеры
var kingSpecialItem = new SpecialItemData();
        kingSpecialItem.setBannerImage("https://storage.c7x.dev/matswuuu/beeswarm/v2.0.2/resources/textures/world/gate_10-world-preview.png")
                .setImage("https://storage.c7x.dev/matswuuu/beeswarm/v2.0.2/resources/textures/item/treat/blueberry.png")
                .setStaticPrice(Currency.DONATE.getKey(), 999)
        .setStaticPrice("gold", 1_399)
                .setKey("king-subscription")
                .setName("Подписка “Король”")
                .setDescription("Почувствуйте себя настоящим героем и защитником этого прекрасного праздника с великолепным набором!")
                .setTags(temporalTagData, limitTagData)
                .setAmount(1)
                .setGift(Currency.DONATE.getKey());
var queenSpecialItem = new SpecialItemData();
        queenSpecialItem.setBannerImage("https://storage.c7x.dev/matswuuu/beeswarm/v2.0.2/resources/textures/world/gate_5-world-preview.png")
                .setImage("https://storage.c7x.dev/matswuuu/beeswarm/v2.0.2/resources/textures/item/treat/blueberry.png")
                .setStaticPrice(Currency.DONATE.getKey(), 111)
        .setStaticPrice("gold", 222)
                .setKey("queen-subscription")
                .setName("Подписка “Королева”")
                .setDescription("Почувствуйте себя настоящей героиней и защитницей этого прекрасного праздника с великолепным набором!")
                .setTags(discountTagData, limitTagData)
                .setAmount(1)
                .setGift(Currency.DONATE.getKey());

var donateSettings = ... 
donateSettings.setBanners(firstBanner, secondBanner)
    .setSpecial(kingSpecialItem, queenSpecialItem);
```

### Товар с наполнением (набор)

![](/assets/donate/item-with-content.png)

```java
// Используется для хранения ItemStack и дальнейшей отправки на клиент 
var itemContent = new ContentItem()
        .setItemStack(new ItemStack(Material.STAINED_CLAY))
        .setRarityColor(Color.LIGHT_ORANGE); // Цвет обводки
var itemContent2 = new ContentItem()
        .setItemStack(new ItemStack(Material.CLAY_BALL))
        .setRarityColor(Color.PURPLE);

// Все предметы в наборе динамично подгружаются на клиент при открытии товара
var item = new DonateItemData()
        .setContent(itemContent, itemContent2);
```

### Подарки

![](/assets/donate/gift.png)

```java
// Список ID валют, за которые можно подарить предмет
var giftCurrencies = new HashSet<String>();
giftCurrencies.add(Currency.DOANTE.getKey());
var item = new DonateItemData()
        .setGift(giftCurrencies);

// Для дальнейшей обработки на сервере используйте PlayerPurchaseGiftEvent
```

### Промокоды
```java
var donateSettings = ...
donateSettings.setPromoCode(true); // Если указать true, то появится кнопка для вводом промокода

// Когда игрок ввел промокод, на сервере вызовется событие PlayerEnterPromoCodeEvent
```
