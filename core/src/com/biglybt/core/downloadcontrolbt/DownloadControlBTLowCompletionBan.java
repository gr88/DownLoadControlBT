/*
 * DownLoadControlBT (unofficial fork experiment). GPL like BiglyBT.
 */
package com.biglybt.core.downloadcontrolbt;

/**
 * Pure decision helper: ban a peer that advertises less than a threshold
 * percentage of the torrent, after a grace period, on every torrent by
 * default. An optional swarm-size filter can limit the rule to torrents
 * with at least N seeds+peers. The rule never depends on whether we have
 * received or sent payload to the peer. Peers without a usable bitfield
 * are skipped (not treated as 0%), even after the grace period. Seeds
 * advertise 100% and are unaffected.
 */
public final class DownloadControlBTLowCompletionBan
{
	public static final String REASON = "low-completion";

	public static final String CFG_ENABLED = "dlcbt.ban.lowcompletion.enabled";
	public static final String CFG_PERCENT = "dlcbt.ban.lowcompletion.percent";
	public static final String CFG_SWARM = "dlcbt.ban.lowcompletion.swarm";
	public static final String CFG_SWARM_LIMIT_ENABLED = "dlcbt.ban.lowcompletion.swarm.limit";
	public static final String CFG_GRACE_SECONDS = "dlcbt.ban.lowcompletion.grace.seconds";

	/** Default: less than 3% of the torrent's pieces. */
	public static final int DEFAULT_PERCENT = 3;
	/** Default N when the optional swarm-size filter is on. */
	public static final int DEFAULT_SWARM = 10;
	/** Default: apply to all torrents (no swarm-size requirement). */
	public static final boolean DEFAULT_SWARM_LIMIT_ENABLED = false;
	/** Default time after connection before the rule can fire. */
	public static final int DEFAULT_GRACE_SECONDS = 60;

	private DownloadControlBTLowCompletionBan()
	{
	}

	public static int
	swarmSize(
		int		connectedSeedsAndPeers,
		int		scrapeSeedsAndPeers )
	{
		return Math.max( Math.max( 0, connectedSeedsAndPeers ), Math.max( 0, scrapeSeedsAndPeers ));
	}

	/**
	 * Piece-completion in thousandths (0..1000) from the peer's bitfield.
	 * Returns -1 if the bitfield is not usable yet (including peers that
	 * never send one).
	 */
	public static int
	completionThousandths(
		boolean		hasBitfield,
		int			piecesHave,
		int			pieceCount )
	{
		if ( !hasBitfield || pieceCount <= 0 || piecesHave < 0 ){
			return -1;
		}
		if ( piecesHave > pieceCount ){
			piecesHave = pieceCount;
		}
		return (int)(( piecesHave * 1000L ) / pieceCount );
	}

	/**
	 * "Less than percentThreshold percent" using integer math:
	 * {@code piecesHave * 100 < percentThreshold * pieceCount}.
	 */
	public static boolean
	belowPercent(
		int		piecesHave,
		int		pieceCount,
		int		percentThreshold )
	{
		if ( pieceCount <= 0 || percentThreshold < 0 || piecesHave < 0 ){
			return false;
		}
		return piecesHave * 100L < percentThreshold * (long)pieceCount;
	}

	public static boolean
	shouldBan(
		boolean		ruleEnabled,
		int			swarmSize,
		int			swarmThreshold,
		boolean		swarmLimitEnabled,
		boolean		hasBitfield,
		int			piecesHave,
		int			pieceCount,
		int			percentThreshold,
		boolean		isSeed,
		long		connectedMs,
		long		graceMs )
	{
		if ( !ruleEnabled || isSeed ){
			return false;
		}
		if ( swarmLimitEnabled && swarmSize < Math.max( 1, swarmThreshold )){
			return false;
		}
		if ( connectedMs < Math.max( 0L, graceMs )){
			return false;
		}
		// No usable bitfield yet (or ever): do not treat the peer as 0%.
		if ( completionThousandths( hasBitfield, piecesHave, pieceCount ) < 0 ){
			return false;
		}
		return belowPercent( piecesHave, pieceCount, percentThreshold );
	}
}
