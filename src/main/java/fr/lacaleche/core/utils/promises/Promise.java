package fr.lacaleche.core.utils.promises;

import fr.lacaleche.core.utils.promises.interfaces.Finally;
import fr.lacaleche.core.utils.promises.interfaces.Reject;
import fr.lacaleche.core.utils.promises.interfaces.Resolve;

public abstract class Promise<T> {

    private boolean isResolve = false;
    private boolean isReject = false;
    private Resolve<T> resolve;
    private Reject<T> reject;
    private Finally<T> aFinally;

    public void then(Resolve<T> resolve) {
        this.then(resolve, null);
    }

    public void then(Reject<T> reject) {
        this.then(null, reject);
    }

    public void then(Finally<T> aFinally) {
        this.then(null, null, aFinally);
    }

    public void then(Resolve<T> resolve, Reject<T> reject) {
        this.then(resolve, reject, null);
    }

    public void then(Resolve<T> resolve, Reject<T> reject, Finally<T> aFinally) {
        this.resolve = resolve;
        this.reject = reject;
        this.aFinally = aFinally;

        this.run();
    }

    public void resolve(T object) {
        if (!this.isReject) {
            if (this.resolve != null) {
                this.isResolve = true;
                this.resolve.done(object);
            }
            this.aFinally(object);
        }
    }

    public void reject(T object) {
        if (!this.isResolve && !this.isReject) {
            if (this.reject != null) {
                this.isReject = true;
                this.reject.done(object);
            }
            this.aFinally(object);
        }
    }

    private void aFinally(T object) {
        if (this.aFinally != null)
            this.aFinally.done(object);
    }

    public abstract void run();


}
