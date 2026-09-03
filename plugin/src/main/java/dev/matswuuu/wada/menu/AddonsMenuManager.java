package dev.matswuuu.wada.menu;

import com.google.gson.JsonDeserializer;
import com.google.gson.JsonPrimitive;
import com.google.gson.JsonSerializer;
import dev.matswuuu.wada.menu.battlepass.BattlePassMenuModule;
import dev.matswuuu.wada.menu.battlepass.IBattlePassMenuModule;
import dev.matswuuu.wada.menu.checkers.CheckersMenuModule;
import dev.matswuuu.wada.menu.checkers.ICheckersMenuModule;
import dev.matswuuu.wada.menu.donate.DonateMenuModule;
import dev.matswuuu.wada.menu.donate.IDonateMenuModule;
import dev.matswuuu.wada.menu.donate.data.DonateSettings;
import dev.matswuuu.wada.menu.game2048.Game2048MenuModule;
import dev.matswuuu.wada.menu.game2048.IGame2048MenuModule;
import dev.matswuuu.wada.menu.gamechess.GameChessMenuModule;
import dev.matswuuu.wada.menu.gamechess.IGameChessMenuModule;
import dev.matswuuu.wada.menu.minesweeper.IMinesweeperMenuModule;
import dev.matswuuu.wada.menu.minesweeper.MinesweeperMenuModule;
import dev.matswuuu.wada.menu.pacman.IPacmanMenuModule;
import dev.matswuuu.wada.menu.pacman.PacmanMenuModule;
import dev.matswuuu.wada.menu.stacktower.IStackTowerMenuModule;
import dev.matswuuu.wada.menu.stacktower.StackTowerMenuModule;
import dev.matswuuu.wada.menu.tictactoe.ITicTacToeMenuModule;
import dev.matswuuu.wada.menu.tictactoe.TicTacToeMenuModule;
import dev.matswuuu.wada.menu.tutorial.ITutorialMenuModule;
import dev.matswuuu.wada.menu.tutorial.TutorialMenuModule;
import gg.cristalix.wada.color.Color;
import gg.cristalix.wada.transfer.ModTransfer;
import io.netty.buffer.ByteBuf;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.bukkit.inventory.ItemStack;
import org.hibernate.validator.messageinterpolation.ParameterMessageInterpolator;
import ru.cristalix.core.GlobalSerializers;

import java.time.Duration;
import java.util.Base64;
import java.util.Set;
import java.util.function.Consumer;
import java.util.stream.Collectors;

public class AddonsMenuManager implements IAddonsMenuManager {

    private final IDonateMenuModule donateMenuModule = new DonateMenuModule();
    private final IBattlePassMenuModule battlePassMenuModule = new BattlePassMenuModule();
    private final ITutorialMenuModule tutorialMenuModule = new TutorialMenuModule();
    private final IGame2048MenuModule game2048MenuModule = new Game2048MenuModule();
    private final ICheckersMenuModule checkersMenuModule = new CheckersMenuModule();
    private final IMinesweeperMenuModule minesweeperMenuModule = new MinesweeperMenuModule();
    private final IGameChessMenuModule gameChessMenuModule = new GameChessMenuModule();
    private final ITicTacToeMenuModule ticTacToeMenuModule = new TicTacToeMenuModule();
    private final IPacmanMenuModule pacmanMenuModule = new PacmanMenuModule();
    private final IStackTowerMenuModule stackTowerMenuModule = new StackTowerMenuModule();

    public AddonsMenuManager() {
        GlobalSerializers.configure(gsonBuilder -> {
            gsonBuilder.registerTypeAdapter(Color.class, (JsonSerializer<Color>) (o, type, context) -> new JsonPrimitive(o.getDecimal()));
            gsonBuilder.registerTypeAdapter(Color.class, (JsonDeserializer<Color>) (jsonElement, type, jsonDeserializationContext) -> {
                int decimal = jsonElement.getAsInt();
                double r = (float) (decimal >> 16 & 255) / 255D;
                double g = (float) (decimal >> 8 & 255) / 255D;
                double b = (float) (decimal & 255) / 255D;
                double alpha = (float) (decimal >> 24 & 255) / 255D;
                return new Color(r, g, b, alpha);
            });
        });
        GlobalSerializers.configure(gsonBuilder -> {
            gsonBuilder.registerTypeAdapter(ItemStack.class, (JsonSerializer<ItemStack>) (o, type, context) -> {
                ByteBuf buffer = new ModTransfer().writeItem(o).getBuffer();
                byte[] bytes = new byte[buffer.readableBytes()];
                buffer.getBytes(buffer.readerIndex(), bytes);
                String base64 = Base64.getEncoder().encodeToString(bytes);
                return new JsonPrimitive(base64);
            });
        });
        GlobalSerializers.configure(gsonBuilder -> {
            gsonBuilder.registerTypeAdapter(Duration.class, (JsonSerializer<Duration>) (o, type, context) -> {
                long millis = o.toMillis();
                return new JsonPrimitive(millis);
            });
        });
    }

    public static <T> void validate(T object) {
        try (ValidatorFactory factory = Validation.byDefaultProvider()
                .configure()
                .messageInterpolator(new ParameterMessageInterpolator())
                .buildValidatorFactory()) {
            Validator validator = factory.getValidator();
            Set<ConstraintViolation<T>> violations = validator.validate(object);

            if (!violations.isEmpty()) {
                String message = violations.stream()
                        .map(v -> "%s: %s".formatted(v.getPropertyPath(), v.getMessage()))
                        .collect(Collectors.joining(", "));
                throw new IllegalArgumentException(message);
            }
        }
    }

    @Override
    public IDonateMenuModule getDonateMenu() {
        return donateMenuModule;
    }

    @Override
    public IBattlePassMenuModule getBattlePassMenu() {
        return battlePassMenuModule;
    }

    @Override
    public ITutorialMenuModule getTutorialMenu() {
        return tutorialMenuModule;
    }

    @Override
    public IGame2048MenuModule getGame2048Menu() {
        return game2048MenuModule;
    }

    @Override
    public ICheckersMenuModule getCheckersMenu() {
        return checkersMenuModule;
    }

    @Override
    public IMinesweeperMenuModule getMinesweeperMenu() {
        return minesweeperMenuModule;
    }

    @Override
    public IGameChessMenuModule getGameChessMenu() {
        return gameChessMenuModule;
    }

    @Override
    public ITicTacToeMenuModule getTicTacToeMenu() {
        return ticTacToeMenuModule;
    }

    @Override
    public IPacmanMenuModule getPacmanMenu() {
        return pacmanMenuModule;
    }

    @Override
    public IStackTowerMenuModule getStackTowerMenu() {
        return stackTowerMenuModule;
    }

}
