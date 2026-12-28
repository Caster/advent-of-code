package com.github.caster.solutions.y2026;

import com.github.caster.shared.BaseSolution2;
import com.github.caster.shared.Expectations;
import lombok.val;

import java.util.Optional;
import java.util.Stack;
import java.util.TreeSet;
import java.util.function.UnaryOperator;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static com.github.caster.shared.Expectations.expect;
import static com.github.caster.shared.input.InputLoader.InputType.EXAMPLE;
import static com.github.caster.shared.input.InputLoader.InputType.INPUT;
import static com.github.caster.shared.input.InputLoader.parseColumns;
import static java.lang.Integer.parseInt;
import static java.lang.Long.parseLong;
import static java.lang.Long.toOctalString;
import static java.util.Arrays.stream;
import static java.util.regex.Pattern.compile;

public final class Day5 extends BaseSolution2 {

    @SuppressWarnings("unused") // used from BaseSolution2
    public static Expectations expectations() {
        return expect(EXAMPLE).toSolveTo(4_268).andPart(2).toSolveTo(35_332_647)
            .alsoExpect(INPUT).toSolveTo(29_224).andPart(2).toSolveTo(38_184_659);
    }

    private interface Button extends UnaryOperator<String> {
        private static Button valueOf(final String representation) {
            return AppendButton.tryValueOf(representation)
                .or(() -> MultiplyButton.tryValueOf(representation))
                .or(() -> DivideButton.tryValueOf(representation))
                .or(() -> ReplaceButton.tryValueOf(representation))
                .or(() -> OctalButton.tryValueOf(representation))
                .or(() -> BackspaceButton.tryValueOf(representation))
                .orElseThrow();
        }
    }

    private record AppendButton(int value) implements Button {
        private static final Pattern REPRESENTATION = compile("\\[(\\d+)]");

        private static Optional<Button> tryValueOf(final String representation) {
            final Matcher appendMatcher;
            if ((appendMatcher = AppendButton.REPRESENTATION.matcher(representation)).matches()) {
                return Optional.of(new AppendButton(parseInt(appendMatcher.group(1))));
            }
            return Optional.empty();
        }

        @Override
        public String apply(final String display) {
            if (display.length() == 4)  return display;
            return "0".equals(display) ? String.valueOf(value) : display + value;
        }
    }

    private record MultiplyButton(int value) implements Button {
        private static final Pattern REPRESENTATION = compile("\\[\\*(\\d+)]");

        private static Optional<Button> tryValueOf(final String representation) {
            final Matcher appendMatcher;
            if ((appendMatcher = MultiplyButton.REPRESENTATION.matcher(representation)).matches()) {
                return Optional.of(new MultiplyButton(parseInt(appendMatcher.group(1))));
            }
            return Optional.empty();
        }

        @Override
        public String apply(final String display) {
            val newValue = String.valueOf(parseLong(display) * value);
            return newValue.length() <= 4 ? newValue : display;
        }
    }

    private record DivideButton(int value) implements Button {
        private static final Pattern REPRESENTATION = compile("\\[/(\\d+)]");

        private static Optional<Button> tryValueOf(final String representation) {
            final Matcher appendMatcher;
            if ((appendMatcher = DivideButton.REPRESENTATION.matcher(representation)).matches()) {
                return Optional.of(new DivideButton(parseInt(appendMatcher.group(1))));
            }
            return Optional.empty();
        }

        @Override
        public String apply(final String display) {
            return String.valueOf(parseLong(display) / value);
        }
    }

    private record ReplaceButton(String source, String target) implements Button {
        private static final Pattern REPRESENTATION = compile("\\[(\\d+)->(\\d+)]");

        private static Optional<Button> tryValueOf(final String representation) {
            final Matcher appendMatcher;
            if ((appendMatcher = ReplaceButton.REPRESENTATION.matcher(representation)).matches()) {
                return Optional.of(
                    new ReplaceButton(appendMatcher.group(1), appendMatcher.group(2))
                );
            }
            return Optional.empty();
        }

        @Override
        public String apply(final String display) {
            return display.replaceAll(source, target);
        }
    }

    private record OctalButton() implements Button {
        private static final String REPRESENTATION = "[oct]";

        private static Optional<Button> tryValueOf(final String representation) {
            return Optional.of(representation)
                .filter(OctalButton.REPRESENTATION::equals)
                .map(_ -> new OctalButton());
        }

        @Override
        public String apply(final String display) {
            val newValue = toOctalString(parseLong(display));
            return newValue.length() <= 4 ? newValue : display;
        }
    }

    private record BackspaceButton() implements Button {
        private static final String REPRESENTATION = "[bksp]";

        private static Optional<Button> tryValueOf(final String representation) {
            return Optional.of(representation)
                .filter(BackspaceButton.REPRESENTATION::equals)
                .map(_ -> new BackspaceButton());
        }

        @Override
        public String apply(final String display) {
            return display.length() > 1 ? display.substring(0, display.length() - 1) : "0";
        }
    }

    @Override
    protected long part1() {
        val buttons = stream(parseColumns(read.firstLine())).map(Button::valueOf).toList();
        val obtainableDisplays = new TreeSet<Long>();
        buttons.forEach(b1 -> buttons.forEach(b2 -> buttons.forEach(b3 ->
            obtainableDisplays.add(
                parseLong(b3.apply(b2.apply(b1.apply("0"))))
            )
        )));
        return obtainableDisplays.stream().mapToLong(Long::longValue).sum();
    }

    @Override
    protected long part2() {
        val buttons = stream(parseColumns(read.firstLine())).map(Button::valueOf).toList();
        val obtainableDisplays = new TreeSet<String>();
        obtainableDisplays.add("0");
        val newDisplaysThisRound = new Stack<String>();
        do {
            obtainableDisplays.addAll(newDisplaysThisRound);
            newDisplaysThisRound.clear();

            buttons.forEach(button -> obtainableDisplays.forEach(display -> {
                val newDisplay = button.apply(display);
                if (!obtainableDisplays.contains(newDisplay)) {
                    newDisplaysThisRound.push(newDisplay);
                }
            }));
        } while (!newDisplaysThisRound.empty());
        return obtainableDisplays.stream().mapToLong(Long::parseLong).sum();
    }

}
