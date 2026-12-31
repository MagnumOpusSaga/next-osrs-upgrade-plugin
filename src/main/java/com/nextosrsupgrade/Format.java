package com.nextosrsupgrade;

import java.util.Locale;

final class Format
{
	private Format()
	{
	}

	/** Compact gp amount: 950 GP, 12.5K, 3.2M, 1.55B. */
	static String gp(long n)
	{
		final long a = Math.abs(n);
		final String sign = n < 0 ? "-" : "";
		if (a >= 1_000_000_000L)
		{
			return sign + String.format(Locale.ROOT, "%.2fB", a / 1e9);
		}
		if (a >= 1_000_000L)
		{
			return sign + String.format(Locale.ROOT, "%.1fM", a / 1e6);
		}
		if (a >= 100_000L)
		{
			return sign + String.format(Locale.ROOT, "%.0fK", a / 1e3);
		}
		if (a >= 1_000L)
		{
			return sign + String.format(Locale.ROOT, "%.1fK", a / 1e3);
		}
		return sign + a + " GP";
	}

	/**
	 * What you actually receive when selling one item on the Grand Exchange: the 2% tax is rounded down
	 * and capped at 5M per item. Some items are tax-exempt, so this is a close estimate, not exact.
	 */
	static long geNet(long price)
	{
		if (price <= 0)
		{
			return 0;
		}
		return price - Math.min(price / 50, 5_000_000L);
	}
}
