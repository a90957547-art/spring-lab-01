package kz.iitu.springlab.account;

/** A checked exception, used to show that @Transactional does NOT roll back for it by default. */
public class TransferFailedException extends Exception {

    public TransferFailedException(String message) {
        super(message);
    }
}
