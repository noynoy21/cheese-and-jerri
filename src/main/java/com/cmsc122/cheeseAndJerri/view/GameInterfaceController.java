package com.cmsc122.cheeseAndJerri.view;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.net.URL;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import com.cmsc122.cheeseAndJerri.model.Maze;
import com.cmsc122.cheeseAndJerri.model.Mouse;
import com.cmsc122.cheeseAndJerri.model.blocks.BlockType;
import com.cmsc122.cheeseAndJerri.model.commands.ClockwiseCommand;
import com.cmsc122.cheeseAndJerri.model.commands.Command;
import com.cmsc122.cheeseAndJerri.model.commands.CounterClockwiseCommand;
import com.cmsc122.cheeseAndJerri.model.commands.ForwardCommand;
import com.cmsc122.cheeseAndJerri.model.commands.PickupCheeseCommand;
import com.cmsc122.cheeseAndJerri.model.commands.RepeatCommand;
import com.cmsc122.cheeseAndJerri.ui.SceneManager;
import com.cmsc122.cheeseAndJerri.ui.Screen;

import javafx.animation.PauseTransition;
import javafx.animation.TranslateTransition;
import javafx.beans.binding.Bindings;
import javafx.beans.binding.NumberBinding;
import javafx.fxml.FXML;
import javafx.geometry.Bounds;
import javafx.geometry.Point2D;
import javafx.geometry.Rectangle2D;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextField;
import javafx.scene.control.TextFormatter;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.ClipboardContent;
import javafx.scene.input.DataFormat;
import javafx.scene.input.Dragboard;
import javafx.scene.input.MouseEvent;
import javafx.scene.input.TransferMode;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.VBox;
import javafx.util.Duration;

public class GameInterfaceController {
    private static final DataFormat BLOCK_DATA_FORMAT =
            new DataFormat("application/x-cheese-jerri-instruction-block");

    @FXML private VBox instructionsPanel;
    @FXML private ScrollPane instructionScroll;
    @FXML private VBox instructionList;
    @FXML private VBox paletteList;
    @FXML private ImageView mazeImage;
    @FXML private ImageView cheeseImage;
    @FXML private ImageView ratImage;
    @FXML private AnchorPane mazeImageAnchor;

    private Maze maze;
    private Mouse mouse;
    private boolean executionInProgress;

    private final Map<String, DragPayload> activeDrags = new HashMap<>();
    private final Map<Node, String> dragIdsByHandle = new IdentityHashMap<>();

    /** Sets up drag/drop and prepares the maze view for the selected maze. */
    @FXML
    private void initialize() {
        installDropTarget(instructionsPanel, instructionList);
        installDropTarget(instructionScroll, instructionList);
        populatePalette();

        // AnchorPane normally relocates managed children during layout. These image views
        // position themselves from bindings and maze coordinates, so let the controller
        // own their layout coordinates.
        mazeImage.setManaged(false);
        cheeseImage.setManaged(false);
        ratImage.setManaged(false);
        cheeseImage.setSmooth(false);
        cheeseImage.setMouseTransparent(true);
        mazeImageAnchor.setMinSize(0, 0);
        NumberBinding mapSize = Bindings.min(mazeImageAnchor.widthProperty(), mazeImageAnchor.heightProperty());
        mazeImage.fitWidthProperty().bind(mapSize);
        mazeImage.fitHeightProperty().bind(mapSize);
        mazeImage.layoutXProperty().bind(mazeImageAnchor.widthProperty().subtract(mapSize).divide(2));
        mazeImage.layoutYProperty().bind(mazeImageAnchor.heightProperty().subtract(mapSize).divide(2));
        mazeImageAnchor.widthProperty().addListener((observable, oldWidth, newWidth) -> updateBoardSpritePositions());
        mazeImageAnchor.heightProperty().addListener((observable, oldHeight, newHeight) -> updateBoardSpritePositions());
    }

    /** Loads the selected maze and its starting mouse sprite into the board views. */
    public void setMaze(Maze maze) {
        this.maze = maze;
        this.mouse = new Mouse(maze);
        mazeImage.setImage(loadImage(maze.getImagePath()));
        cheeseImage.setImage(loadImage("/images/sprites/cheese.png"));

        ratImage.setSmooth(false);
        showRatDirection();
        updateBoardSpritePositions();
    }

    /** Loads an image from the application's classpath and reports a missing resource clearly. */
    private Image loadImage(String resourcePath) {
        URL imageUrl = getClass().getResource(resourcePath);
        if (imageUrl == null) {
            throw new IllegalArgumentException("Image resource not found: " + resourcePath);
        }
        return new Image(imageUrl.toExternalForm());
    }

    /** Keeps the mouse centered in its entrance cell as the square maze image resizes. */
    private void updateRatPosition() {
        if (maze == null || mouse == null || mazeImage.getImage() == null || ratImage.getImage() == null) {
            return;
        }

        double scale = getMazeScale();
        if (scale <= 0) {
            return;
        }

        double mapSize = Math.min(mazeImageAnchor.getWidth(), mazeImageAnchor.getHeight());
        double mapX = (mazeImageAnchor.getWidth() - mapSize) / 2.0;
        double mapY = (mazeImageAnchor.getHeight() - mapSize) / 2.0;
        double cellSize = maze.getCellSize() * scale;
        Rectangle2D mouseCrop = ratImage.getViewport();
        double mouseAspectRatio = mouseCrop.getWidth() / mouseCrop.getHeight();
        double mouseWidth = mouseAspectRatio >= 1 ? cellSize : cellSize * mouseAspectRatio;
        double mouseHeight = mouseAspectRatio >= 1 ? cellSize / mouseAspectRatio : cellSize;

        ratImage.setFitWidth(mouseWidth);
        ratImage.setFitHeight(mouseHeight);
        ratImage.setLayoutX(mapX + mouse.getX() * scale - mouseWidth / 2.0);
        ratImage.setLayoutY(mapY + mouse.getY() * scale - mouseHeight / 2.0);
    }

    /** Repositions the rat and cheese when the board is resized or its state changes. */
    private void updateBoardSpritePositions() {
        updateRatPosition();
        updateCheesePosition();
    }

    /** Keeps the cheese centered in its randomly selected cell and hides it after collection. */
    private void updateCheesePosition() {
        if (maze == null || mouse == null || mazeImage.getImage() == null || cheeseImage.getImage() == null) {
            return;
        }

        double scale = getMazeScale();
        if (scale <= 0) {
            return;
        }

        double mapSize = Math.min(mazeImageAnchor.getWidth(), mazeImageAnchor.getHeight());
        double mapX = (mazeImageAnchor.getWidth() - mapSize) / 2.0;
        double mapY = (mazeImageAnchor.getHeight() - mapSize) / 2.0;
        double cheeseSize = maze.getCellSize() * scale * 0.72;

        cheeseImage.setFitWidth(cheeseSize);
        cheeseImage.setFitHeight(cheeseSize);
        cheeseImage.setLayoutX(mapX + mouse.getCheeseX() * scale - cheeseSize / 2.0);
        cheeseImage.setLayoutY(mapY + mouse.getCheeseY() * scale - cheeseSize / 2.0);
        cheeseImage.setVisible(!mouse.hasCheese());
    }

    /** Returns the current scale from source-image pixels to displayed maze pixels. */
    private double getMazeScale() {
        if (mazeImage.getImage() == null) {
            return 0;
        }
        double mapSize = Math.min(mazeImageAnchor.getWidth(), mazeImageAnchor.getHeight());
        return mapSize <= 0 ? 0 : mapSize / mazeImage.getImage().getWidth();
    }

    /** Loads the sprite and crop belonging to the mouse's current facing direction. */
    private void showRatDirection() {
        ratImage.setImage(loadImage(mouse.getDirection().getSpritePath()));
        ratImage.setViewport(new Rectangle2D(
                mouse.getDirection().getCropX(), mouse.getDirection().getCropY(),
                mouse.getDirection().getCropWidth(), mouse.getDirection().getCropHeight()));
    }

    /** Animates the sprite from its previous view position to the model's updated position. */
    private void animateMouseMove(double previousX, double previousY, Runnable onFinished) {
        double scale = getMazeScale();
        if (scale <= 0) {
            onFinished.run();
            return;
        }

        double deltaX = (mouse.getX() - previousX) * scale;
        double deltaY = (mouse.getY() - previousY) * scale;

        TranslateTransition movement = new TranslateTransition(Duration.millis(220), ratImage);
        movement.setByX(deltaX);
        movement.setByY(deltaY);
        movement.setOnFinished(event -> {
            ratImage.setTranslateX(0);
            ratImage.setTranslateY(0);
            updateRatPosition();
            onFinished.run();
        });
        movement.play();
    }

    /** Removes all top-level instructions, including any repeat blocks and their nested contents. */
    @FXML
    private void clearInstructions() {
        instructionList.getChildren().clear();
    }

    @FXML 
    private void gotoMainMenu() {
        SceneManager.get().show(Screen.MAIN_MENU);
    }

    /** Builds the current block tree and executes its command nodes in order. */
    @FXML
    private void executeInstructions() {
        if (executionInProgress) {
            return;
        }
        executionInProgress = true;
        if (mouse.hasCheese()) {
            System.out.println(mouse.hasCheese());
            resetRatToCheeseCell();
        } else {
            resetRatToStart();
        }
        executeCommands(buildCommandList(instructionList), 0, () -> executionInProgress = false);
    }

    /** Converts the visible blocks in a container into an ordered command list. */
    private List<Command> buildCommandList(VBox container) {
        List<Command> commands = new ArrayList<>();

        for (Node block : container.getChildren()) {
            if (isPlaceholder(block)) {
                continue;
            }

            if (block instanceof RepeatBlock repeatBlock) {
                repeatBlock.commitRepeatCount();
                RepeatCommand repeatCommand = new RepeatCommand(repeatBlock.getRepeatCount());
                for (Command child : buildCommandList(repeatBlock.contents)) {
                    repeatCommand.addInstruction(child);
                }
                commands.add(repeatCommand);
            } else if (block.getUserData() instanceof BlockType type) {
                commands.add(createCommand(type));
            }
        }

        return commands;
    }

    /** Returns the mouse to the selected maze's start position and facing direction. */
    private void resetRatToStart() {
        if (mouse == null) {
            return;
        }

        mouse.resetToStart();
        ratImage.setTranslateX(0);
        ratImage.setTranslateY(0);
        showRatDirection();
        updateBoardSpritePositions();
    }

    /** Returns the mouse to the collected-cheese cell while keeping its cheese state. */
    private void resetRatToCheeseCell() {
        if (mouse == null) {
            return;
        }

        mouse.resetToCheeseCell();
        ratImage.setTranslateX(0);
        ratImage.setTranslateY(0);
        showRatDirection();
        updateBoardSpritePositions();
    }

    /** Calls each command's action and recursively runs children for repeat commands. */
    private void executeCommands(List<Command> commands, int index, Runnable onFinished) {
        if (index >= commands.size()) {
            onFinished.run();
            return;
        }

        Command command = commands.get(index);
        Runnable continueExecution = () -> executeCommands(commands, index + 1, onFinished);

        if (command instanceof RepeatCommand repeat) {
            executeRepeat(repeat, 0, continueExecution);
            return;
        }

        int previousRow = mouse.getRow();
        int previousColumn = mouse.getColumn();
        double previousX = mouse.getX();
        double previousY = mouse.getY();
        Maze.Direction previousDirection = mouse.getDirection();

        boolean commandResult = command.execute(mouse);
        if (!commandResult) {
            if (command instanceof PickupCheeseCommand) {
                handleInvalidCheesePickup();
            } else {
                handleWallCollision();
            }
            return;
        }

        if (command instanceof PickupCheeseCommand) {
            clearInstructions();
            resetRatToCheeseCell();
            executionInProgress = false;
            return;
        }

        updateCheesePosition();

        if (mouse.getRow() != previousRow || mouse.getColumn() != previousColumn) {
            animateMouseMove(previousX, previousY, continueExecution);
        } else if (mouse.getDirection() != previousDirection) {
            showRatDirection();
            updateBoardSpritePositions();
            pauseThen(continueExecution);
        } else {
            continueExecution.run();
        }
    }

    /** Stops execution, warns about the blocked step, then resets the mouse when dismissed. */
    private void handleWallCollision() {
        String resetTarget = mouse.hasCheese() ? "the cheese cell" : "the maze entrance";
        showExecutionWarning(
                "Wall encountered",
                "The mouse cannot move forward.",
                "Execution has stopped. Close this warning to return the mouse to " + resetTarget + ".");
        if (mouse.hasCheese()) {
            resetRatToCheeseCell();
        } else {
            resetRatToStart();
        }
    }

    /** Shows a warning; dismissing it restores the mouse to start or to its collected-cheese cell. */
    private void showExecutionWarning(String title, String header, String message) {
        Alert warning = new Alert(Alert.AlertType.WARNING);
        warning.setTitle(title);
        warning.setHeaderText(header);
        warning.setContentText(message);

        if (ratImage.getScene() != null) {
            warning.initOwner(ratImage.getScene().getWindow());
        }

        warning.setOnHidden(event -> {
            if (mouse != null && mouse.hasCheese()) {
                resetRatToCheeseCell();
            } else {
                resetRatToStart();
            }
            executionInProgress = false;
        });

        warning.show();
    }

    /** Creates the leaf command object represented by a non-repeat block type. */
    private Command createCommand(BlockType type) {
        return switch (type) {
            case FORWARD -> new ForwardCommand();
            case COUNTER_CLOCKWISE -> new CounterClockwiseCommand();
            case CLOCKWISE -> new ClockwiseCommand();
            case PICKUP_CHEESE -> new PickupCheeseCommand();
            case REPEAT -> throw new IllegalArgumentException(
                    "Repeat blocks must be converted with their child commands.");
        };
    }

    /** Warns when a pickup block runs away from the cheese or after it was already collected. */
    private void handleInvalidCheesePickup() {
        boolean alreadyCollected = mouse.hasCheese();
        showExecutionWarning(
                alreadyCollected ? "Cheese already collected" : "Cheese not found",
                alreadyCollected
                        ? "The mouse already has the cheese."
                        : "The mouse is not on the cheese cell.",
                alreadyCollected
                        ? "Execution has stopped. Close this warning to return the mouse to the cheese cell."
                        : "Execution has stopped. Close this warning to reset the mouse and cheese.");
    }

    /** Executes a repeat node's children sequentially for its configured number of iterations. */
    private void executeRepeat(RepeatCommand repeat, int iteration, Runnable onFinished) {
        if (iteration >= repeat.getRepeatCount() || repeat.getChildren().isEmpty()) {
            onFinished.run();
            return;
        }
        executeCommands(repeat.getChildren(), 0,
                () -> executeRepeat(repeat, iteration + 1, onFinished));
    }

    /** Adds a short pause so turn commands are visible before the next instruction runs. */
    private void pauseThen(Runnable action) {
        PauseTransition pause = new PauseTransition(Duration.millis(120));
        pause.setOnFinished(event -> action.run());
        pause.play();
    }

    /** Creates one draggable palette button for every available block type. */
    private void populatePalette() {
        for (BlockType type : BlockType.values()) {
            Button paletteBlock = createBlockButton(type, true);
            paletteList.getChildren().add(paletteBlock);
        }
    }

    /** Makes a surface accept block drops and inserts accepted blocks into its destination. */
    private void installDropTarget(Node surface, VBox destination) {
        surface.setOnDragOver(event -> {
            DragPayload payload = getPayload(event.getDragboard());
            if (payload != null) {
                event.acceptTransferModes(TransferMode.COPY_OR_MOVE);
                addStyleClass(surface, "drop-target-active");
            }
            event.consume();
        });

        surface.setOnDragExited(event -> {
            surface.getStyleClass().remove("drop-target-active");
            event.consume();
        });

        surface.setOnDragDropped(event -> {
            DragPayload payload = getPayload(event.getDragboard());
            boolean dropped = false;

            if (payload != null) {
                Node block = payload.fromPalette ? createProgramBlock(payload.type) : payload.source;
                int insertionIndex = findInsertionIndex(destination, event.getSceneX(), event.getSceneY());
                VBox sourceContainer = block.getParent() instanceof VBox parent ? parent : null;
                int previousIndex = sourceContainer == destination
                        ? visibleIndexOf(destination, block)
                        : -1;

                if (previousIndex >= 0 && previousIndex < insertionIndex) {
                    insertionIndex--;
                }

                VBox previousContainer = detachFromParent(block);

                removePlaceholder(destination);
                insertionIndex = Math.max(0, Math.min(insertionIndex, destination.getChildren().size()));
                destination.getChildren().add(insertionIndex, block);

                if (previousContainer != null && previousContainer != destination) {
                    addPlaceholderIfEmpty(previousContainer);
                }

                payload.droppedInInstructions = true;
                dropped = true;
            }

            surface.getStyleClass().remove("drop-target-active");
            event.setDropCompleted(dropped);
            event.consume();
        });
    }

    /** Finds the insertion position by comparing the pointer with each block's vertical midpoint. */
    private int findInsertionIndex(VBox destination, double sceneX, double sceneY) {
        Point2D point = destination.sceneToLocal(sceneX, sceneY);
        int index = 0;

        for (Node child : destination.getChildren()) {
            if (isPlaceholder(child)) {
                continue;
            }

            Bounds bounds = child.getBoundsInParent();
            if (point.getY() < bounds.getMinY() + bounds.getHeight() / 2.0) {
                return index;
            }
            index++;
        }

        return index;
    }

    /** Returns a block's position while ignoring placeholder labels. */
    private int visibleIndexOf(VBox container, Node block) {
        int index = 0;
        for (Node child : container.getChildren()) {
            if (isPlaceholder(child)) {
                continue;
            }
            if (child == block) {
                return index;
            }
            index++;
        }
        return -1;
    }

    /** Resolves the drag payload token stored on the dragboard to its active drag data. */
    private DragPayload getPayload(Dragboard dragboard) {
        if (!dragboard.hasContent(BLOCK_DATA_FORMAT)) {
            return null;
        }

        Object value = dragboard.getContent(BLOCK_DATA_FORMAT);
        return value instanceof String token ? activeDrags.get(token) : null;
    }

    /** Removes a block from its current parent and returns the VBox it came from, if any. */
    private VBox detachFromParent(Node block) {
        Parent parent = block.getParent();
        if (parent instanceof VBox previousContainer) {
            previousContainer.getChildren().remove(block);
            return previousContainer;
        }
        if (parent instanceof Pane pane) {
            pane.getChildren().remove(block);
        }
        return null;
    }

    /** Adds an empty-slot hint when a repeat block has no child blocks left. */
    private void addPlaceholderIfEmpty(VBox container) {
        if (container.getStyleClass().contains("repeat-slot")
                && container.getChildren().isEmpty()) {
            Label placeholder = new Label("DROP BLOCKS HERE");
            placeholder.getStyleClass().add("repeat-placeholder");
            container.getChildren().add(placeholder);
        }
    }

    /** Removes the placeholder label from a container before inserting a real block. */
    private void removePlaceholder(VBox container) {
        container.getChildren().removeIf(this::isPlaceholder);
    }

    /** Identifies the instructional hint label used for an empty repeat slot. */
    private boolean isPlaceholder(Node node) {
        return node.getStyleClass().contains("repeat-placeholder");
    }

    /** Creates a palette or program button and attaches its drag behavior. */
    private Button createBlockButton(BlockType type, boolean fromPalette) {
        Button block = new Button(fromPalette && type == BlockType.REPEAT ? "REPEAT" : type.getLabel());
        styleBlock(block, type, fromPalette);
        configureDragSource(block, block, type, fromPalette);
        return block;
    }

    /** Creates the program-node UI, using a composite container for repeat blocks. */
    private Node createProgramBlock(BlockType type) {
        if (type == BlockType.REPEAT) {
            return new RepeatBlock();
        }
        return createBlockButton(type, false);
    }

    /** Applies the model type, CSS classes, sizing, and button settings to a block node. */
    private void styleBlock(Node block, BlockType type, boolean paletteBlock) {
        block.getStyleClass().addAll("instruction-block", type.getCssClass());
        block.setUserData(type);
        if (paletteBlock) {
            block.getStyleClass().add("palette-block");
        } else {
            block.getStyleClass().add("program-block");
        }
        block.setFocusTraversable(false);
        if (block instanceof Button button) {
            button.setMnemonicParsing(false);
        }
        if (block instanceof javafx.scene.control.Control control) {
            control.setMaxWidth(Double.MAX_VALUE);
        }
    }

    /** Starts a drag from the handle and removes moved program blocks that were not dropped successfully. */
    private void configureDragSource(Node dragHandle, Node representedBlock,
                                     BlockType type, boolean fromPalette) {
        dragHandle.setOnDragDetected(event -> beginDrag(event, dragHandle, representedBlock, type, fromPalette));
        dragHandle.setOnDragDone(event -> {
            String token = dragIdsByHandle.remove(dragHandle);
            DragPayload payload = token == null ? null : activeDrags.remove(token);
            if (payload != null
                    && !payload.fromPalette
                    && !payload.droppedInInstructions) {
                removeProgramBlock(payload.source);
            }
            event.consume();
        });
    }

    /** Removes a program block from its instruction container and restores an empty-slot hint if needed. */
    private void removeProgramBlock(Node block) {
        Parent parent = block.getParent();
        if (!(parent instanceof VBox container)) {
            return;
        }

        if (container == instructionList || container.getStyleClass().contains("repeat-slot")) {
            container.getChildren().remove(block);
            addPlaceholderIfEmpty(container);
        }
    }

    /** Starts a copy drag from the palette or a move drag from the instruction program. */
    private void beginDrag(MouseEvent event, Node dragHandle, Node representedBlock,
                           BlockType type, boolean fromPalette) {
        Dragboard dragboard = dragHandle.startDragAndDrop(
                fromPalette ? TransferMode.COPY : TransferMode.MOVE);
        String token = UUID.randomUUID().toString();
        activeDrags.put(token, new DragPayload(type, representedBlock, fromPalette));
        dragIdsByHandle.put(dragHandle, token);

        ClipboardContent content = new ClipboardContent();
        content.put(BLOCK_DATA_FORMAT, token);
        dragboard.setContent(content);
        event.consume();
    }

    /** Adds a CSS class only when the node does not already have it. */
    private void addStyleClass(Node node, String styleClass) {
        if (!node.getStyleClass().contains(styleClass)) {
            node.getStyleClass().add(styleClass);
        }
    }

    private static final class DragPayload {
        private final BlockType type;
        private final Node source;
        private final boolean fromPalette;
        private boolean droppedInInstructions;

        /** Stores the data needed to identify and finish one active block drag. */
        private DragPayload(BlockType type, Node source, boolean fromPalette) {
            this.type = type;
            this.source = source;
            this.fromPalette = fromPalette;
        }
    }

    private final class RepeatBlock extends VBox {
        private final VBox contents = new VBox(6.0);
        private final TextField repeatCountField = new TextField("3");
        private int repeatCount = 3;

        /** Creates a repeat block with an editable count and a nested drop target. */
        private RepeatBlock() {
            getStyleClass().addAll("instruction-block", "instruction-repeat", "repeat-block");
            setMaxWidth(Double.MAX_VALUE);
            setUserData(BlockType.REPEAT);
            configureDragSource(this, this, BlockType.REPEAT, false);

            Label title = new Label("REPEAT ×");
            title.getStyleClass().add("repeat-title");
            title.setFocusTraversable(false);

            repeatCountField.getStyleClass().add("repeat-count");
            repeatCountField.setAccessibleText("Repeat count");
            repeatCountField.setTooltip(new javafx.scene.control.Tooltip(
                    "Enter a repeat count; decimal values are rounded down."));
            repeatCountField.setTextFormatter(new TextFormatter<String>(change ->
                    change.getControlNewText().matches("\\d*(\\.\\d*)?") ? change : null));
            repeatCountField.addEventFilter(MouseEvent.DRAG_DETECTED, event -> event.consume());
            repeatCountField.setOnAction(event -> commitRepeatCount());
            repeatCountField.focusedProperty().addListener((observable, wasFocused, isFocused) -> {
                if (!isFocused) {
                    commitRepeatCount();
                }
            });

            HBox header = new HBox(6.0, title, repeatCountField);
            header.getStyleClass().add("repeat-header");

            contents.getStyleClass().add("repeat-slot");
            contents.setFillWidth(true);
            addPlaceholderIfEmpty(contents);
            installDropTarget(contents, contents);

            getChildren().addAll(header, contents);
        }

        /** Floors a valid decimal count to an integer, restoring the previous value on invalid input. */
        private void commitRepeatCount() {
            try {
                String input = repeatCountField.getText();
                if (input == null || input.isBlank() || input.equals(".")) {
                    throw new NumberFormatException("No repeat count entered");
                }

                repeatCount = new BigDecimal(input)
                        .setScale(0, RoundingMode.FLOOR)
                        .intValueExact();
                repeatCountField.setText(Integer.toString(repeatCount));
            } catch (NumberFormatException | ArithmeticException invalidCount) {
                repeatCountField.setText(Integer.toString(repeatCount));
            }
        }

        /** Returns the last committed repeat count for building the RepeatCommand node. */
        private int getRepeatCount() {
            return repeatCount;
        }
    }
}
