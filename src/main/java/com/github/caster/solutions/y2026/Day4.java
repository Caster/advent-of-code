package com.github.caster.solutions.y2026;

import com.github.caster.shared.BaseSolution2;
import com.github.caster.shared.Expectations;
import lombok.val;

import java.util.stream.Stream;

import static com.github.caster.shared.Expectations.expect;
import static com.github.caster.shared.input.InputLoader.InputType.EXAMPLE;
import static com.github.caster.shared.input.InputLoader.InputType.EXAMPLE2;
import static com.github.caster.shared.input.InputLoader.InputType.INPUT;
import static com.github.caster.shared.stream.StreamUtils.stream;
import static java.util.stream.Collectors.joining;
import static java.util.stream.IntStream.iterate;
import static java.util.stream.IntStream.range;

public final class Day4 extends BaseSolution2 {

    private final char[] COLORS = {'r', 'o', 'y', 'g', 'b', 'v'};

    @SuppressWarnings("unused") // used from BaseSolution2
    public static Expectations expectations() {
        return expect(EXAMPLE).toSolveTo(16)
            .alsoExpect(EXAMPLE2).andPart(2).toSolveTo(16)
            .alsoExpect(INPUT).toSolveTo(7_835).andPart(2).toSolveTo(1_832);
    }

    @Override
    protected long part1() {
        return read.lines().mapToLong(this::shortestInstructionSequenceThatPrints).sum();
    }

    private long shortestInstructionSequenceThatPrints(final String barcode) {
      return range(1, barcode.length())
          .filter(numInstructions -> canBePrintedWith(barcode, numInstructions, 0))
          .findFirst()
          .orElse(barcode.length());
    }

    private boolean canBePrintedWith(
        final String barcode,
        final int numInstructionsLeft,
        final int currIndex
    ) {
        if (numInstructionsLeft <= 0)  return true;

        val nextColor = barcode.charAt(currIndex);
        val numInstructions = currIndex + numInstructionsLeft;
        if (nextColor != '?' && colorsAtInterval(barcode, currIndex, numInstructions)
                .anyMatch(color -> !canBePrintedBy(color, nextColor))) {
            return false;
        }
        if (nextColor == '?' && stream(COLORS).noneMatch(tryColor ->
            colorsAtInterval(barcode, currIndex, numInstructions)
                .allMatch(color -> canBePrintedBy(color, tryColor)))) {
            return false;
        }

        return canBePrintedWith(barcode, numInstructionsLeft - 1, currIndex + 1);
    }

    private Stream<Character> colorsAtInterval(
        final String barcode,
        final int startExclusive,
        final int step
    ) {
        return iterate(startExclusive + step, i -> i < barcode.length(), i -> i + step)
            .mapToObj(barcode::charAt);
    }

    private boolean canBePrintedBy(final char color, final char instruction) {
        return color == '?' || color == instruction;
    }

    @Override
    protected long part2() {
        return shortestInstructionSequenceThatPrints(read.lines().collect(joining()));
    }

}
