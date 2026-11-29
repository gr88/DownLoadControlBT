/*
 * DownLoadControlBT (unofficial fork experiment). GPL like BiglyBT.
 */
package com.biglybt.core.downloadcontrolbt;

/**
 * Pure decision helper: on a popular swarm, ban a peer we are downloading
 * from if that peer advertises less than a threshold percentage of the
 * torrent. New leechers at 0% that we are only uploading to are not banned
 * when {@code downloadSourcesOnly} is true (the default).
 */
public final class DownloadControlBTLowCompletionBan
{
	public static final String REASON = "low-completion";

	public static final String CFG_ENABLED = "dlcbt.ban.lowcompletion.enabled";
	public static final String CFG_PERCENT = "dlcbt.ban.lowcompletion.percent";
	public static final String CFG_SWARM = "dlcbt.ban.lowcompletion.swarm";
	public static final String CFG_GRACE_SECONDS = "dlcbt.ban.lowcompletion.grace.seconds";
	public static final String CFG_DOWNLOAD_SOURCES_ONLY = "dlcbt.ban.lowcompletion.downloadsources";

	/** Default: less than 3% of the torrent's pieces. */
	public static final int DEFAULT_PERCENT = 3;
	/** Default popular-swarm size (seeds + leechers), using the larger of connected and scrape counts. */
	public static final int DEFAULT_SWARM = 50;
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
	 * Returns -1 if the bitfield is not usable yet.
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
		boolean		hasBitfield,
		int			piecesHave,
		int			pieceCount,
		int			percentThreshold,
		boolean		isSeed,
		boolean		hasDownloadedFromPeer,
		boolean		downloadSourcesOnly,
		long		connectedMs,
		long		graceMs )
	{
		if ( !ruleEnabled || isSeed ){
			return false;
		}
		if ( swarmSize < Math.max( 1, swarmThreshold )){
			return false;
		}
		if ( downloadSourcesOnly && !hasDownloadedFromPeer ){
			return false;
		}
		if ( connectedMs < Math.max( 0L, graceMs )){
			return false;
		}
		if ( completionThousandths( hasBitfield, piecesHave, pieceCount ) < 0 ){
			return false;
		}
		return belowPercent( piecesHave, pieceCount, percentThreshold );
	}
}
