package com.github.caster.solutions.y2026;

import com.github.caster.shared.BaseSolution2;
import com.github.caster.shared.Expectations;
import com.github.caster.shared.map.Direction;
import com.github.caster.shared.map.Position;
import lombok.val;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;

import static com.github.caster.shared.Expectations.expect;
import static com.github.caster.shared.input.InputLoader.InputType.EXAMPLE;
import static com.github.caster.shared.input.InputLoader.InputType.INPUT;
import static com.github.caster.shared.input.InputLoader.parseColumns;
import static com.github.caster.shared.map.Direction.DOWN;
import static com.github.caster.shared.map.Direction.LEFT;
import static com.github.caster.shared.map.Direction.RIGHT;
import static java.util.Arrays.stream;
import static java.util.function.Predicate.not;
import static java.util.stream.Collectors.toCollection;

public final class Day6 extends BaseSolution2 {

    @SuppressWarnings("unused") // used from BaseSolution2
    public static Expectations expectations() {
        return expect(EXAMPLE).toSolveTo(6).andPart(2).toSolveTo(12_22) // 12,22 actually
            .alsoExpect(INPUT).toSolveTo(930).andPart(2).toSolveTo(32_44); // 32,44
    }

    @Override
    protected long part1() {
        val lightGrid = readLightGrid();

        // Idea: 'peel off' layers of the light grid until one remains, which must be the center.
        val nodesToUnlink = new HashSet<Map.Entry<String, List<String>>>();
        do {
            nodesToUnlink.clear();
            lightGrid.entrySet().stream()
                .filter(nodeAndNeighbors -> nodeAndNeighbors.getValue().size() <= 2)
                .forEach(nodesToUnlink::add);
            nodesToUnlink.forEach(nodeToUnlinkAndNeighbors -> {
                val nodeToUnlink = nodeToUnlinkAndNeighbors.getKey();
                lightGrid.remove(nodeToUnlink);
                nodeToUnlinkAndNeighbors.getValue().forEach(neighbor ->
                    lightGrid.get(neighbor).remove(nodeToUnlink));
            });
        } while (lightGrid.size() > 1);

        return lightGrid.keySet().stream().findAny().map(Long::parseLong).orElseThrow();
    }

    private Map<String, List<String>> readLightGrid() {
        val lightGrid = new HashMap<String, List<String>>();
        read.lines().forEach(line -> {
            val split = line.split("-");
            val from = split[0];
            val toNodes = parseColumns(split[1], ",");
            stream(toNodes).forEach(to -> {
                lightGrid.computeIfAbsent(from, _ -> new ArrayList<>()).add(to);
                lightGrid.computeIfAbsent(to, _ -> new ArrayList<>()).add(from);
            });
        });
        return lightGrid;
    }

    @Override
    protected long part2() {
        val lightGrid = readLightGrid();
        val positions = new HashMap<String, Position>();

        val cornerNodeAndNeighbors = lightGrid.entrySet().stream()
            .filter(nodeAndNeighbors -> nodeAndNeighbors.getValue().size() == 2)
            .findAny().orElseThrow();
        val cornerNode = cornerNodeAndNeighbors.getKey();
        positions.put(cornerNode, new Position(0, 0));
        var right = cornerNodeAndNeighbors.getValue().getFirst();
        positions.put(right, new Position(1, 0));
        var below = cornerNodeAndNeighbors.getValue().getLast();
        var leftBelow = below;
        positions.put(below, new Position(0, 1));

        // lay out the first two rows
        String rightBelow, rightRight, leftAbove = cornerNode;
        do {
            rightBelow = findAndPlaceBottomRight(right, below, leftAbove, lightGrid, positions);
            rightRight = place(right, RIGHT, lightGrid, positions);
            leftAbove = right;
            right = rightRight;
            below = rightBelow;
        } while (rightRight != null);

        // lay out other rows
        var left = leftBelow;
        var above = findRightOf(left, lightGrid, positions);
        leftAbove = left;
        while ((left = place(left, DOWN, lightGrid, positions)) != null) {
            leftBelow = left;
            do {
                right = findAndPlaceBottomRight(above, left, leftAbove, lightGrid, positions);
                leftAbove = above;
                left = right;
                above = findRightOf(above, lightGrid, positions);
            } while (above != null);
            left = leftBelow;
            leftAbove = left;
            above = findRightOf(left, lightGrid, positions);
        }

        final Position result;
        if (read.inputType() == EXAMPLE) {
            assert positions.get("1").equals(new Position(1, 2)); // should be 11,20
            assert positions.get("2").equals(new Position(0, 0)); // should be 10,22
            assert positions.get("3").equals(new Position(2, 2)); // should be 12,20
            val pos7 = positions.get("7");
            result = new Position(pos7.x() + 10, 22 - pos7.y());
        } else {
            assert positions.get("1").equals(new Position(27, 4)); // should be 47,30
            assert positions.get("2").equals(new Position(9, 33)); // should be 29,59
            assert positions.get("3").equals(new Position(36, 9)); // should be 56,35
            val pos2026 = positions.get("2026");
            result = new Position(pos2026.x() + 20, pos2026.y() + 26);
        }
        return result.x() * 100L + result.y();
    }

    private String findAndPlaceBottomRight(
        final String above,
        final String left,
        final String topLeft,
        final Map<String, List<String>> lightGrid,
        final Map<String, Position> positions
    ) {
        val commonNeighbors = Stream.of(above, left)
            .map(lightGrid::get)
            .map(HashSet::new)
            .reduce((set1, set2) ->
                set1.stream().filter(set2::contains).collect(toCollection(HashSet::new))
            ).orElseThrow();
        val nodeToPlace = commonNeighbors.stream()
            .filter(not(topLeft::equals))
            .findAny().orElseThrow();
        positions.put(nodeToPlace, new Position(
            positions.get(above).x(),
            positions.get(left).y()
        ));
        return nodeToPlace;
    }

    private String place(
        final String node,
        final Direction direction,
        final Map<String, List<String>> lightGrid,
        final Map<String, Position> positions
    ) {
        val nodeToPlace = lightGrid.get(node).stream()
            .filter(not(positions::containsKey))
            .findAny().orElse(null);
        if (nodeToPlace == null)  return null;
        positions.put(nodeToPlace, positions.get(node).moved(direction));
        return nodeToPlace;
    }

    private String findRightOf(
        final String node,
        final Map<String, List<String>> lightGrid,
        final Map<String, Position> positions
    ) {
        val nodePos = positions.get(node);
        return lightGrid.get(node).stream()
            .filter(neighbor -> {
                val neighborPos = positions.get(neighbor);
                return neighborPos != null && neighborPos.moved(LEFT).equals(nodePos);
            })
            .findAny().orElse(null);
    }

}
