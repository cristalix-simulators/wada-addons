# WADA-Addons

Готовые визуальные решения

## Changelog

### 0.0.51
- Фикс переноса в БП

### 0.0.49
- В BattlePassSettings добавлен setEnableLevelSkip(boolean) и setEnableGift(boolean)

### 0.0.45 - 0.0.48
- Исправлена загрузка обычного (не persistent) мода

### 0.0.44
- Исправлен баг с балансом в донат меню

### 0.0.43
- Исправлен NPE в TutorialArchiveMenu

### 0.0.42
- Теперь IModDeliveryService используется, если зарегистрирован в CoreAPI
- Добавлен метод Wada.initialize(wada, persistent) для использования persistent мода

### 0.0.41
- Фикс DonateObjectCustomizer 

### 0.0.40
- Фикс DonateObjectCustomizer

### 0.0.39
- Добавлен DonateObjectCustomizer

### 0.0.38
- Фикс null subtitle в Tutorial

### 0.0.37
- Добавлен метод для открытия туториалов на своих модах

### 0.0.36
- Добавлена возможность установить ItemStack в DonateItemData вместо картинки. Будет использоваться, если image == null
- Исправлен размер маски в категориях

### 0.0.35
- Добавлены кнопки в DonateMenu для скролла категорий

### 0.0.34
- Исправлен размер Mask в DonateMenu у ScrollView категорий 

### 0.0.33
- Добавлен Mask в DonateMenu у ScrollView категорий

### 0.0.32
- Добавлен image, title, description, amount в ContentItem. Использовать можно вместо ItemStack
- Добавлен backgroundColor, textColor в TagData
- Switcher в DonateMenu заменен на ScrollView + кнопки
- Исправлен баг с неправильным размером описания в DonateMenu

### 0.0.31
- Добавлен WadaAddons.initialize(ru.cristalix.wada.Wada)

### 0.0.30
- Убрано использование Class#newInstance на стороне мода

### 0.0.29
- Теперь если время, указанное в BattlePassSettings#getEndDate, прошло, строка станет пустой

### 0.0.28
- Исправлен BattlePassItem#setColor

### 0.0.27
- Выравнивание валют в DonateMenu по правому краю

### 0.0.26
- Исправлены анимации модальных окон в DonateMenu
- Теперь предмет можно подарить, если !DonateItemData#getGift().isEmpty() && BalanceData#getPurchasedItems().contains(DonateItemData#getKey)

### 0.0.25
- Добавлен TutorialPlayerData, TutorialPlayerDataProvider, PlayerReadTopicEvent для отображения доступных и прочитанных топиков  

### 0.0.24
- Добавлен DonateItemMetadataKey
- Добавлен Map<String, Map<DonateItemMetadataKey, String>> itemsMetadataMap в BalanceData для установки метадаты предмета

### 0.0.23
- Добавлено поле для установки субтайтла для каждой страницы - TutorialTopicData.Page#setSubtitle
- TutorialTopicData#subtitle теперь deprecated, используйте TutorialTopicData.Page#subtitle
- Изменен подсчет размеров в TutorialArchiveMenu
- Исправлен поиск в TutorialArchiveMenu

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
    implementation("dev.matswuuu.wada:addons:0.0.51") // Актуальную версию смотрите в репозитории
}

```

### Инициализация в плагине
```java
var plugin = ... // Ваш плагин
var wada = Wada.initialize(plugin);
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

### DonateObjectCustomizer
```java
donateMenu.setDonateCustomizer((player, donateObject) -> {
    // Тут проверяем нужный ли это нам предмет и изменяем его
    // Таким образом, например, можно получить скидку из сервиса
    // и установить ее. Либо поменять тег для конкретного игрока
    if (donateObject instanceof DonateItemData data) {
        var testTag = new TagData("--", "Тестовое");
        data.setTags(testTag);
    }
    return true;
});
```


## BattlePass

![](/assets/battle-pass/battle-pass-reward.png)
![](/assets/battle-pass/battle-pass-missions.png)

### Базовое использование

```java
var battlePassSettings = new BattlePassSettings()
        // Дата окончания. Если указать -1, то не будет показываться
        .setEndDate(System.currentTimeMillis() + Duration.ofDays(90).toMillis());
var battlePassMenu = WadaAddons.get().getMenuManager().getBattlePassMenu();
battlePassMenu.setBattlePassSettings(battlePassSettings);

// Храните данные игрока любым удобным способом. Возвращайте их в виде BattlePassData
battlePassMenu.setPlayerDataProvider(player -> {
    val data = new BattlePassData()
        .setTiers(Set.of("free", "donate")) // Доступные тиры игрока
        .setExperience(100) // Текущий прогресс
        .setLevel(1) // Текущий уровень
        .setMissionPeriods(Arrays.asList(period1, period2, period3)) // Задания игрока
        .setClaimedRewards(Map.of( // Награды, которые игрок уже забрал
                1, Set.of("free"), // 1 - уровень, Set.of("free") - тиры, за которые игрок забрал награду
                2, Set.of("free", "donate"),
                3, Set.of()
        ));
    return CompletableFuture.completedFuture(data);
});
```

## Награды
```java
var levels = new ArrayList<BattlePassLevel>();

for (int i = 1; i <= 50; i++) {
    var item = new ItemStack(Material.CLAY_BALL, i); // Награда за тир "free"
    var item2 = new ItemStack(Material.CLAY_BALL, i); // Награда за тир "donate"
    if (i == 50) {
        // Если ItemStack установить NBT для отображения персонализации,
        // то при наведении на этот предмет в меню БП будет тултип с рендером 
        // игрока и этой персонализации
        item = NBTUtils.setString(item, "p13nModelId", "6dc67d4e-6498-4d6c-ac21-c7b734ad56ee");
        item2 = NBTUtils.setString(item, "p13nModelId", "6c53c2c4-a450-4d12-b8f0-65a314f6d0d6");
    }

    var freeItem = new BattlePassItem()
            .setItem(item);
    var donateItem = new BattlePassItem()
            .setItem(item2)
            .setColor(new Color(224, 118, 20, 0.62));

    var level = new BattlePassLevel()
            .setRequiredExperience(i * 1_000) // Количество опыта, необходимое, чтобы получить награду
            .addItem("free", freeItem) // Награда за "free" тир. Тиров может быть сколько угодно (чаще всего - 2)
            .addItem("donate", donateItem);
    levels.add(level);
}

var battlePassSettings = ...
battlePassSettings.setLevels(levels);
```

## Задания
```java
// Пример заданий
var missions1 = new ArrayList<BattlePassMission>();
for (var i = 1; i <= 10; i++) {
    var mission = new BattlePassMission()
        .setText("Убейте улитку")
        .setRequired(i * 10) // Количество чего-то, что необходимо, чтобы выполнить задание
        .setExperienceReward(i * 100) // Награда в виде опыта БП
        .setProgress(i * 5); // Текущий прогресс выполнения
        missions.add(mission);
}

var missions2 = new ArrayList<BattlePassMission>();
for (var i = 1; i <= 5; i++) {
    var mission = new BattlePassMission()
        .setText("Убейте жука")
        .setRequired(i * 30)
        .setExperienceReward(i * 150)
        .setProgress(i * 3);
        missions.add(mission);
}

// Если указать время обновление -1 (например, если это сезонное задание),
// то не будет показано время обновления
var period1 = new BattlePassMissionPeriod()
        .setText("Ежечасные")
        .setMissions(missions1); 
var period2 = new BattlePassMissionPeriod()
        .setText("Ежедневные")
        .setUpdateTime(Duration.ofHours(7).toMillis())
        .setMissions(missions2);
```

### BattlePassInfoProvider

Используется, чтобы отправлять на клиент различную информацию 

```java
// Пример реализации
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class BeeSwarmBattlePassInfoProvider implements BattlePassInfoProvider {

    DonateService donateService;

    // Используется для получения текста, который отображается в модалке
    // с покупкой премиального БП
    @Override
    public String getBuyModalText(Player player) {
        var price = donateService.getDiscountPrice(player.getUniqueId(), "donate-battle-pass", 1);
        return I18n.of(I18N.BEESWARM_BATTLE_PASS_MENU_BUY_MODAL_INFO_TEXT, price);
    }

    // Используется для получения текста, который отображается в модалке
    // с дарением премиального БП
    @Override
    public String getGiftModalText(Player player) {
        var price = donateService.getDiscountPrice(player.getUniqueId(), "gift-donate-battle-pass", 1);
        return I18n.of(I18N.BEESWARM_BATTLE_PASS_MENU_GIFT_MODAL_INFO_TEXT, price);
    }

    // Используется для получения текста, который отображается в модалке
    // с покупкой пропуска уровней
    @Override
    public String getSkipLevelModalText(Player player, int levels) {
        var originalPrice = 0;
        var price = 0;
        var discount = 0;

        if (levels > 0) {
            var donateProperties = donateService.getDonateItem("skip-battle-pass-level");
            originalPrice = donateProperties.getPrice(1) * levels;
            price = donateProperties.getPrice(levels);
            discount = ((originalPrice - price) / originalPrice) * 100;
        }

        return I18n.of(I18N.BEESWARM_BATTLE_PASS_MENU_SKIP_LEVEL_MODAL_INFO_TEXT, levels, originalPrice, discount, price);
    }

}
```

### PlayerBuyBattlePassEvent

Вызывается, когда игрок покупает боевой пропуск

```java
// Пример обработки
@EventHandler
public void onEvent(PlayerBuyBattlePassEvent event) {
    var player = event.getPlayer();
    var gamePlayer = GamePlayerUtil.getGamePlayer(player);
    var battlePassData = gamePlayer.getBattlePassData();

    if (battlePassData.getTiers().contains(BattlePassConfiguration.DONATE_TIER)) {
        MessageUtil.sendMessage(gamePlayer, I18N.BEESWARM_BATTLE_PASS_NOTIFICATION_ALREADY_YOU);
        return;
    }

    var future = donateService.buy(player, "donate-battle-pass", 1).thenAccept(result -> {
        if (result.isSuccess()) battlePassData.getTiers().add(BattlePassConfiguration.DONATE_TIER);
    });
    event.setUpdateFuture(future); // По завершению на клиент отправится обновленная информация
}
```

### PlayerClaimBattlePassItemEvent

Вызывается, когда игрок забирает (кликает по предмету) за пройденный (открытый) уровень

```java
// Пример обработки
@EventHandler
public void onEvent(PlayerClaimBattlePassItemEvent event) {
    var gamePlayer = GamePlayerUtil.getGamePlayer(event.getPlayer());
    var level = event.getLevel();
    var tier = event.getTier();
    battlePassService.rewardPlayer(gamePlayer, level, tier);
}
```

### PlayerGetBattlePassMissionXpEvent

Вызывается, когда игрок забирает (кликает) награду за завершенное задание

```java
// Пример обработки
@EventHandler
public void onEvent(PlayerGetBattlePassMissionXpEvent event) {
    var gamePlayer = GamePlayerUtil.getGamePlayer(event.getPlayer());
    var missionData = (BattlePassMissionData) event.getMission();
    battlePassService.addMissionXp(gamePlayer, missionData);
}
```

### PlayerGiftBattlePassEvent

Вызывается, когда один игрок дарит другому премиальный БП

```java
@EventHandler
public void onEvent(PlayerGiftBattlePassEvent event) {
    var giver = event.getPlayer();
    var target = event.getTarget();
    var giverPlayer = GamePlayerUtil.getGamePlayer(giver);
    
    // ... Дальнейшая обработка
}
```

### PlayerSkipLevelBattlePassEvent

Вызывается, когда игрок покупает пропуск уровней

```java
// Пример обработки
@EventHandler
public void onEvent(PlayerSkipLevelBattlePassEvent event) {
    var player = event.getPlayer();
    var levels = event.getLevels();

    // Пример реализации доната
    var future = donateService.buy(player, "skip-battle-pass-level", levels).thenAccept(result -> {
        if (result != null && !result.isSuccess()) return;

        var gamePlayer = GamePlayerUtil.getGamePlayer(player);
        var battlePassData = gamePlayer.getBattlePassData();
        battlePassData.setLevel(battlePassData.getLevel() + levels);
    });
    event.setUpdateFuture(future); // По завершению на клиент отправится обновленная информация
}
```

## TutorialArchiveMenu & TutorialMenu

*TutorialMenu*
![](/assets/tutorial/tutorial-menu.png)
*TutorialArchiveMenu*
![](/assets/tutorial/tutorial-archive-menu.png)

### Базовое использование

```java
// Класс со всеми топиками
var tutorialSettings = new TutorialSettings();

var tutorialMenu = wadaAddons.getMenuManager().getTutorialMenu();
tutorialMenu.setTutorialMenuSettings(tutorialSettings);

// Этот ID берется из указанного ранее TutorialSettings,
// в котором должен быть TutorialTopicData с этим ID
var topicId = "my-super-topic-id"; 
var players = ...
// Открываем меню с туториалом игроку (-ам)
tutorialMenu.openTutorial(topicId, players);

// Открываем меню всех туториалов игроку (-ам)
tutorialMenu.openArchive(players);
```

### Секции, топики
```java
// Пример создания топика
// Это топик используется и в меню архива (скрин 2), и просто для показа игроку (скрин 1)
var pages1 = new ArrayList<TutorialTopicData.Page>();
val pagesCount = 1 + new Random().nextInt(5);
for (var i = 0; i < pagesCount; i++) {
    val page = new TutorialTopicData.Page()
            // Картинку необязательно устанавливать
            .setImage(new Random().nextBoolean() ? "https://storage.c7x.dev/matswuuu/beeswarm/v2.0.2/resources/textures/world/gate_20-world-preview.png" : null)
            .setText("veeeeeeeeeeery long tutorial text");
    pages1.add(page);
}

var pages2 = new ArrayList<TutorialTopicData.Page>();
for (var i = 0; i < pagesCount; i++) {
val page = new TutorialTopicData.Page()
        .setText("veeeeeeeeeeery long tutorial text. Second edition");
    pages2.add(page);
}

var tutorial1 = new TutorialTopicData()
        .setId("my-super-topic-id") // Уникальный ID топика, по которому можно будет открыть его
        .setTitle("title 1") // Заголовок 
        .setPages(pages1); // Страницы. Должна быть как минимум 1
var tutorial2 = new TutorialTopicData()
        .setId("my-super-topic-id-2")
        .setTitle("title 2")
        .setPages(pages2);

// Пример создания секций
var section1 = new TutorialSectionData()
        .setSectionName("section 1") // Название секции
        .setSectionDescription("section description 1") // Тултип при наведении на название секции
        .setTopics(tutorials1); // Топики этой секциии
var section2 = new TutorialSectionData()
        .setSectionName("section 2")
        .setSectionDescription("section description 2")
        .setTopics(tutorials1);
var sections = new ArrayList<TutorialSectionData>();
sections.add(section1);
sections.add(section2);

var tutorialSettings ...
tutorialSettings.setSections(sections);
```

### TutorialPlayerData

Используется, чтобы:
- Передать на клиент доступные топики для прочтения. В этом случае, игрок сможет открыть только их
- Передать на клиент список прочитанных топиков. Все остальные, которых нет в этом списке, будут отмечены как непрочитанные  

#### TutorialPlayerDataProvider
Используется каждый раз при открытии меню с архивом туториалов для получения актуальной информации (TutorialPlayerData).

Если не установить свой (использовать дефолтный), то все топики будут доступны и прочитаны

```java
// Устанавливаем поставщик
var tutorialMenu = WadaAddons.get().getMenuManager().getTutorialMenu();
tutorialMenu.setPlayerDataProvider(player -> {
    return new TutorialPlayerData()
            .setAvailableTopics(...) // Здесь нужно указать ID доступных игроку топиков
            .setReadTopics(...) // Здесь нужно указать ID топиков, которые игрок уже прочитал
});
```

#### PlayerReadTopicEvent
Вызывается каждый раз, когда игрок открывает непрочитанный топик

```java
// Пример обработки
@EventHandler
public void onEvent(PlayerReadTopicEvent event) {
    var player = event.getPlayer();
    var topicId = event.getTopicId(); // ID прочитанного топика
    
    // Предположим, что мы храним прочитанные топики в нашем GamePlayer
    var gamePlayer = gamePlayerService.getGamePlayer(player); // Получаем наш GamePlayer 
    gamePlayer.getReadTopics().add(topicId); // Сохраняем ему прочитанный топик
}
```


### TutorialSearchMode

CLIENT - ищет топики по схожему тексту в заголовках<br>
CLIENT_AGGRESSIVE - ищет топики по схожему тексту в заголовках и текстах на всех страницах<br>
SERVER - обращается к серверу для поиска топиков<br>

```java
// Устанавливаем режим поиска
var tutorialSettings = ...;
tutorialSettings.setSearchMode(TutorialSearchMode.CLIENT_AGGRESSIVE);
```

```java
// Пример реализации поиска через обращение к серверу
// Кейсы использования минимальны, поэтому рекомендуется
// использовать поиск топиков на стороне клиента 
public class SCPSearchEngine implements SearchEngine {

    @Override
    public List<String> search(Player player, // Игрок, который ищет
                               int currentSection, // Индекс секции, в который игрок ищет топики
                               String input) { // Текст, который игрок ввел
        if (currentSection != 0) return List.of();

        // Предположим, что есть топики с ID "scp-106" и "scp-096"
        // По какой-то неведомой причине мы хотим обрабатывать это на сервере
        return input.contains("scp") ? List.of("scp-106", "scp-096") : List.of();
    }

}

```

### Использование модального окна

Для начала необходимо добавить `implementation("dev.matswuuu.wada:tutorial:0.0.1")` (актуальную версию смотрите на репозитории) в зависимости вашего мода
Для попытки открытия модального окна необходимо использовать ITutorialMenuModule#openTutorial(String topicId, boolean force, Player... players)
с параметром `force = false`. Благодаря этому мод отправляет (если открыто какое-либо меню на клиенте) в канал `w3:menu:tt:try:open` информацию с нужным топиком

```java
val tutorialModal = new TutorialModal(); // Модальное окно для туториала 
screen.addModal(tutorialModal); // Добавляем окно

// Инициализируем слушатель в момент загрузки мода
TutorialManager.init();
```