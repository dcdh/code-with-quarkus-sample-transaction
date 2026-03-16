package org.acme;

import com.arjuna.ats.jta.UserTransaction;
import io.quarkus.logging.Log;
import jakarta.transaction.SystemException;

public class NoTransactionService implements Service {

    @Override
    public int doSomething() {
        try {
            int status = UserTransaction.userTransaction().getStatus();
            Log.info(status);
            return status;
        } catch (SystemException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public int doSomething(final Service service) {
        return service.doSomething();
    }
}
