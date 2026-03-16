package org.acme;

import com.arjuna.ats.jta.UserTransaction;
import io.quarkus.narayana.jta.QuarkusTransaction;
import io.quarkus.narayana.jta.QuarkusTransactionException;
import io.quarkus.test.junit.QuarkusTest;
import jakarta.inject.Inject;
import jakarta.transaction.SystemException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

@QuarkusTest
public class TransactionPlaygroundTest {

    @Inject
    TransactionalService transactionalService;

    @Test
    void shouldBeTransactional() {
        assertEquals(0, transactionalService.doSomething());
    }

    @Test
    void shouldNotBeTransactional() {
        assertEquals(6, new NoTransactionService().doSomething());
    }

    @Test
    void shouldBeTransactionalWithServiceTransactionInjectionOnNotTransactionalService() {
        assertEquals(0, new NoTransactionService().doSomething(transactionalService));
    }

    @Test
    void shouldBeTransactionalWithServiceTransactionInjectionOnTransactionalService() {
        assertEquals(0, transactionalService.doSomething(new NoTransactionService()));
    }

    @Test
    void shouldAllBeTransactional() {
        assertThrows(QuarkusTransactionException.class, () -> QuarkusTransaction.requiringNew().run(() -> {
            assertEquals(0, transactionalService.doSomething());
            assertEquals(0, new NoTransactionService().doSomething());
            assertEquals(0, transactionalService.doSomething());
            assertEquals(0, new NoTransactionService().doSomething(new NoTransactionService()));
            try {
                new BoomNoTransactionalService().doSomething();
            } catch (Exception e) {
                try {
                    UserTransaction.userTransaction().rollback();
                } catch (SystemException ex) {
                    throw new RuntimeException(ex);
                }
            }
            assertEquals(1, transactionalService.doSomething());
            assertEquals(1, new NoTransactionService().doSomething());
        }));
    }
    // pour debugger poser un point d'arrêt dans la méthode rollback de com.arjuna.ats.internal.jta.transaction.arjunacore.TransactionImple
    // depend du context ...
}
