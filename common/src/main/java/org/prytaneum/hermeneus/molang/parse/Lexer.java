// Token set adapted from mocha (MIT), see META-INF/LICENSE-mocha.txt.
package org.prytaneum.hermeneus.molang.parse;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

final class Lexer {

    private static final Pattern TOKEN = Pattern.compile("""
        (?<space>\\s+)\
        |(?<NUMBER>\\d+(?:\\.\\d*)?(?:[eE][+-]?\\d+)?)[fF]?\
        |'(?<STRING>[^']*)'\
        |(?<IDENTIFIER>[A-Za-z_]\\w*(?:\\.[A-Za-z_]\\w*)*)\
        |(?<SYMBOL>==|!=|<=|>=|&&|\\|\\||\\?\\?|->|[-+*/<>!=?:;,()\\[\\]{}])""");

    private Lexer() {
    }

    static List<Token> tokenize(String source) {
        var tokens = new ArrayList<Token>();
        Matcher matcher = TOKEN.matcher(source);
        int position = 0;

        while (position < source.length()) {
            if (!matcher.region(position, source.length()).lookingAt()) {
                throw new IllegalArgumentException("Unexpected character '" + source.charAt(position) + "' at " + position);
            }

            token(matcher).ifPresent(tokens::add);
            position = matcher.end();
        }

        tokens.add(new Token(Token.Type.END, "", position));
        return tokens;
    }

    private static Optional<Token> token(Matcher matcher) {
        return Arrays.stream(Token.Type.values())
            .filter(type -> type != Token.Type.END && matcher.group(type.name()) != null)
            .findFirst()
            .map(type -> new Token(type, matcher.group(type.name()), matcher.start()));
    }
}
