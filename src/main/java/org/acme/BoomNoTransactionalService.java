package org.acme;

public class BoomNoTransactionalService {

    public int doSomething() {
        throw new RuntimeException("BOOM");
    }
}
