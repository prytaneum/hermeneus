package org.prytaneum.hermeneus.molang.parse;

record Token(Type type, String text, int position) {

    enum Type {
        NUMBER, STRING, IDENTIFIER, SYMBOL, END
    }
}
