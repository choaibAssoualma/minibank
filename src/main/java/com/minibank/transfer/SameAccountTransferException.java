package com.minibank.transfer;

public class SameAccountTransferException extends RuntimeException {
    public SameAccountTransferException(){
        super("tu ne peux pas faire un transfer depuis le meme compte ");
    }
}