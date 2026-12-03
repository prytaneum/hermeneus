package org.prytaneum.hermeneus.molang;

record Token(Type type, String text, int position) {

    enum Type {
        NUMBER, STRING, IDENTIFIER, SYMBOL, END
    }
}
