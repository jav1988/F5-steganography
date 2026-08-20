package crypt;

import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;

/**
 * F5Random: generate a deterministic pseudo-random sequence seeded by password.
 * The original version used the JDK internal class
 * sun.security.provider.SecureRandom, which is blocked by the module system
 * (java.base) since JDK 9 and raises IllegalAccessError.
 * Now it uses the standard SecureRandom (SHA1PRNG) instead, so embedding and
 * extracting with the same password reproduce the same sequence.
 */
public class F5Random {
    private SecureRandom random=null;
    private byte[] b=null;

    public F5Random(byte[] password) {
        try {
            random = SecureRandom.getInstance("SHA1PRNG");
        } catch (NoSuchAlgorithmException e) {
            random = new SecureRandom();
        }
        random.setSeed(password);
        b = new byte[1];
    }

    // get a random integer 0 ... (maxValue-1)
    public int getNextValue(int maxValue) {
	int retVal = getNextByte()
			| (getNextByte() << 8)
			| (getNextByte() << 16)
			| (getNextByte() << 24);
	retVal %= maxValue;
	if (retVal<0)
	    retVal += maxValue;
	return retVal;
    }

    // get a random byte
    public int getNextByte() {
	random.nextBytes(b);
	return b[0];
    }
}
