package com.cmsc122.cheeseAndJerri.view;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import com.cmsc122.cheeseAndJerri.model.blocks.BlockType;
import com.cmsc122.cheeseAndJerri.model.commands.Command;
import com.cmsc122.cheeseAndJerri.model.commands.ForwardCommand;
import com.cmsc122.cheeseAndJerri.model.commands.PickupCheeseCommand;
import com.cmsc122.cheeseAndJerri.model.commands.RepeatCommand;
import com.cmsc122.cheeseAndJerri.model.commands.TurnLeftCommand;
import com.cmsc122.cheeseAndJerri.model.commands.TurnRightCommand;

import javafx.fxml.FXML;
import javafx.geometry.Bounds;
import javafx.geometry.Point2D;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextField;
import javafx.scene.control.TextFormatter;
import javafx.scene.input.ClipboardContent;
import javafx.scene.input.DataFormat;
import javafx.scene.input.Dragboard;
import javafx.scene.input.MouseEvent;
import javafx.scene.input.TransferMode;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.VBox;

public class GameInterfaceController {
    private static final DataFormat BLOCK_DATA_FORMAT =
            new DataFormat("application/x-cheese-jerri-instruction-block");

    @FXML private VBox instructionsPanel;
    @FXML private ScrollPane instructionScroll;
    @FXML private VBox instructionList;
    @FXML private VBox paletteList;

    private final Map<String, DragPayload> activeDrags = new HashMap<>();
    private final Map<Node, String> dragIdsByHandle = new IdentityHashMap<>();

    @FXML
    private void initialize() {
        installDropTarget(instructionsPanel, instructionList);
        installDropTarget(instructionScroll, instructionList);
        populatePalette();
    }

    @FXML
    private void clearInstructions() {
        instructionList.getChildren().clear();
    }

    @FXML
    private void executeInstructions() {
        executeCommands(buildCommandList(instructionList));
    }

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

    private Command createCommand(BlockType type) {
        return switch (type) {
            case FORWARD -> new ForwardCommand();
            case TURN_LEFT -> new TurnLeftCommand();
            case TURN_RIGHT -> new TurnRightCommand();
            case PICKUP_CHEESE -> new PickupCheeseCommand();
            case REPEAT -> throw new IllegalArgumentException(
                    "Repeat blocks must be converted with their child commands.");
        };
    }

    private void executeCommands(List<Command> commands) {
        for (Command command : commands) {
            if (command instanceof ForwardCommand forward) {
                forward.forward();
            } else if (command instanceof TurnLeftCommand turnLeft) {
                turnLeft.turnLeft();
            } else if (command instanceof TurnRightCommand turnRight) {
                turnRight.turnRight();
            } else if (command instanceof PickupCheeseCommand pickupCheese) {
                pickupCheese.pickupCheese();
            } else if (command instanceof RepeatCommand repeat) {
                for (int i = 0; i < repeat.getRepeatCount(); i++) {
                    executeCommands(repeat.getChildren());
                }
            }
        }
    }

    private void populatePalette() {
        for (BlockType type : BlockType.values()) {
            Button paletteBlock = createBlockButton(type, true);
            paletteList.getChildren().add(paletteBlock);
        }
    }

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

    private DragPayload getPayload(Dragboard dragboard) {
        if (!dragboard.hasContent(BLOCK_DATA_FORMAT)) {
            return null;
        }

        Object value = dragboard.getContent(BLOCK_DATA_FORMAT);
        return value instanceof String token ? activeDrags.get(token) : null;
    }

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

    private void addPlaceholderIfEmpty(VBox container) {
        if (container.getStyleClass().contains("repeat-slot")
                && container.getChildren().isEmpty()) {
            Label placeholder = new Label("DROP BLOCKS HERE");
            placeholder.getStyleClass().add("repeat-placeholder");
            container.getChildren().add(placeholder);
        }
    }

    private void removePlaceholder(VBox container) {
        container.getChildren().removeIf(this::isPlaceholder);
    }

    private boolean isPlaceholder(Node node) {
        return node.getStyleClass().contains("repeat-placeholder");
    }

    private Button createBlockButton(BlockType type, boolean fromPalette) {
        Button block = new Button(fromPalette && type == BlockType.REPEAT ? "REPEAT" : type.getLabel());
        styleBlock(block, type, fromPalette);
        configureDragSource(block, block, type, fromPalette);
        return block;
    }

    private Node createProgramBlock(BlockType type) {
        if (type == BlockType.REPEAT) {
            return new RepeatBlock();
        }
        return createBlockButton(type, false);
    }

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

        private int getRepeatCount() {
            return repeatCount;
        }
    }
}
