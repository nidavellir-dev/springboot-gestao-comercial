package com.davidandredaniel.springbootaula01.exception;

public class ProdutoComPrecoNaoDefinidoException extends RuntimeException {
    public ProdutoComPrecoNaoDefinidoException(String message) {
        super(message);
    }
}
