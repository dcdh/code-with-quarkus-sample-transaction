package org.acme;

import com.arjuna.ats.jta.UserTransaction;
import io.quarkus.logging.Log;
import io.quarkus.narayana.jta.QuarkusTransaction;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.transaction.SystemException;
import jakarta.transaction.Transactional;

@ApplicationScoped
@Transactional
public class TransactionalService implements Service {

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
