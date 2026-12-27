package com.github.caster.solutions.y2026;

import com.github.caster.shared.BaseSolution2;
import com.github.caster.shared.Expectations;
import lombok.val;

import java.util.Map;
import java.util.concurrent.atomic.AtomicLong;

import static com.github.caster.shared.Expectations.expect;
import static com.github.caster.shared.input.InputLoader.InputType.EXAMPLE;
import static com.github.caster.shared.input.InputLoader.InputType.EXAMPLE2;
import static com.github.caster.shared.input.InputLoader.InputType.EXAMPLE3;
import static com.github.caster.shared.input.InputLoader.InputType.EXAMPLE4;
import static com.github.caster.shared.input.InputLoader.InputType.INPUT;
import static com.github.caster.shared.stream.StreamUtils.stream;
import static java.lang.Math.floorMod;
import static java.util.Comparator.comparing;
import static java.util.Map.entry;
import static java.util.stream.Collectors.joining;
import static java.util.stream.Collectors.toMap;

public final class Day2 extends BaseSolution2 {

    private static final String COLORS = "roygbv";
    private static final long NUM_COLORS = COLORS.length();
    private static final Map<Character, Long> COLOR_DISTANCE = stream(COLORS.toCharArray())
        .map(color -> entry(color, floorMod(COLORS.indexOf(color) - 1, NUM_COLORS) + 1))
        .collect(toMap(Map.Entry::getKey, Map.Entry::getValue));

    @SuppressWarnings("unused") // used from BaseSolution2
    public static Expectations expectations() {
        return expect(EXAMPLE).toSolveTo(16).andPart(2).toSolveTo(32)
            .alsoExpect(EXAMPLE2).toSolveTo(11).andPart(2).toSolveTo(33)
            .alsoExpect(EXAMPLE3).toSolveTo(30).andPart(2).toSolveTo(55)
            .alsoExpect(EXAMPLE4).toSolveTo(35).andPart(2).toSolveTo(103)
            .alsoExpect(INPUT).toSolveTo(3_559).andPart(2).toSolveTo(5_833);
    }

    @Override
    protected long part1() {
        val program = read.firstLine();
        return traveledDistance(program);
    }

    private static long traveledDistance(final String program) {
        val currentPosition = new AtomicLong();
        return program.chars()
            .map(COLORS::indexOf)
            .mapToLong(position -> floorMod(position - currentPosition.get(), NUM_COLORS))
            .map(distance -> {
                currentPosition.getAndUpdate(position -> (position + distance) % NUM_COLORS);
                return distance == 0 ? NUM_COLORS : distance;
            })
            .sum();
    }

    @Override
    protected long part2() {
        val program = read.lines().skip(read.inputType() == INPUT ? 0 : 1).findAny().orElseThrow();
        val sortedProgram = stream(program.toCharArray())
            .sorted(comparing(COLOR_DISTANCE::get).reversed())
            .map(String::valueOf)
            .collect(joining());
        return traveledDistance(sortedProgram);
    }

}
