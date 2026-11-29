/*
 * DownLoadControlBT (unofficial fork experiment). GPL like BiglyBT.
 */
package com.biglybt.core.downloadcontrolbt;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import com.biglybt.core.config.COConfigurationManager;
import com.biglybt.core.download.DownloadManager;
import com.biglybt.ui.config.ConfigSectionDownloadControlBT;
import com.biglybt.ui.config.ConfigSectionDownloadControlBTRules;

public class DownloadControlBTNov29Test
{
	@AfterEach
	public void
	reset()
	{
		DownloadControlBTBanService.get().unbanAllOwn();
		COConfigurationManager.removeParameter( DownloadControlBTDefaults.CFG_PROFILE );
		COConfigurationManager.removeParameter( DownloadControlBTDefaults.CFG_AUTOFIT_ENABLED );
		COConfigurationManager.removeParameter( DownloadControlBTDefaults.CFG_AUTOFIT_SECONDS );
		COConfigurationManager.removeParameter( DownloadControlBTDefaults.CFG_SEQUENTIAL_BLOCKS );
		COConfigurationManager.removeParameter( DownloadControlBTDefaults.FLAG_DEFAULTS_V20261129 );
		COConfigurationManager.removeParameter( DownloadControlBTLowCompletionBan.CFG_ENABLED );
		COConfigurationManager.removeParameter( DownloadControlBTBanService.CFG_ENABLED );
	}

	@Test
	public void
	autofitIsOffByDefaultAndRequiresTheNewSwitch()
	{
		assertThat( DownloadControlBTDefaults.DEFAULT_AUTOFIT_ENABLED ).isFalse();
		assertThat( DownloadControlBTDefaults.isAutofitEnabled( true, false, 360 )).isFalse();
		assertThat( DownloadControlBTDefaults.isAutofitEnabled( true, true, 0 )).isFalse();
		assertThat( DownloadControlBTDefaults.isAutofitEnabled( false, true, 360 )).isFalse();
		assertThat( DownloadControlBTDefaults.isAutofitEnabled( true, true, 360 )).isTrue();
		// Seconds default is kept so turning the switch on restores the 6-minute cadence.
		assertThat( DownloadControlBTDefaults.DEFAULT_AUTOFIT_SECONDS ).isEqualTo( 360 );
	}

	@Test
	public void
	columnDefaultWidthsFollowTwentyPercentAndComfortableFloors()
	{
		int app = 2000;
		int twenty = 400;
		assertThat( DownloadControlBTColumnDefaults.percentOfWidth( app, 20 )).isEqualTo( twenty );
		assertThat( DownloadControlBTColumnDefaults.defaultWidthPx( "name", false, app, 10, 20, -1 )).isEqualTo( twenty );
		assertThat( DownloadControlBTColumnDefaults.defaultWidthPx( "pieces", true, app, 10, 20, -1 )).isEqualTo( twenty );
		assertThat( DownloadControlBTColumnDefaults.defaultWidthPx( "path", false, app, 10, 20, -1 )).isEqualTo( twenty );
		int size = DownloadControlBTColumnDefaults.defaultWidthPx( "size", false, app, 10, 20, -1 );
		int done = DownloadControlBTColumnDefaults.defaultWidthPx( "done", false, app, 10, 20, -1 );
		int pct = DownloadControlBTColumnDefaults.defaultWidthPx( "%", false, app, 10, 20, -1 );
		int remaining = DownloadControlBTColumnDefaults.defaultWidthPx( "remaining", false, app, 10, 20, -1 );
		int priority = DownloadControlBTColumnDefaults.defaultWidthPx( "priority", false, app, 10, 20, -1 );
		assertThat( size ).isGreaterThanOrEqualTo( 80 ).isLessThanOrEqualTo( twenty );
		assertThat( done ).isGreaterThanOrEqualTo( 80 ).isLessThanOrEqualTo( twenty );
		assertThat( pct ).isGreaterThanOrEqualTo( 56 ).isLessThanOrEqualTo( twenty );
		assertThat( remaining ).isGreaterThanOrEqualTo( 80 ).isLessThanOrEqualTo( twenty );
		assertThat( priority ).isGreaterThanOrEqualTo( 70 ).isLessThanOrEqualTo( twenty );
	}

	@Test
	public void
	pieceNumberColumnWidthFitsDigitCount()
	{
		int w10 = DownloadControlBTColumnDefaults.computePieceNumberColumnWidth( 9 );
		int w1000 = DownloadControlBTColumnDefaults.computePieceNumberColumnWidth( 1000 );
		int wMany = DownloadControlBTColumnDefaults.computePieceNumberColumnWidth( 999999 );
		assertThat( w10 ).isGreaterThanOrEqualTo( DownloadControlBTColumnDefaults.PIECE_NUMBER_MIN_PX );
		assertThat( w1000 ).isGreaterThan( w10 );
		assertThat( wMany ).isGreaterThan( w1000 );
		assertThat( DownloadControlBTColumnDefaults.defaultWidthPx( "#", false, 2000, 10, 20, 12345 ))
			.isEqualTo( DownloadControlBTColumnDefaults.computePieceNumberColumnWidth( 12345 ));
	}

	@Test
	public void
	sequentialBlocksDefaultOn()
	{
		assertThat( DownloadControlBTDefaults.DEFAULT_SEQUENTIAL_BLOCKS ).isTrue();
		COConfigurationManager.setParameter( DownloadControlBTDefaults.CFG_PROFILE, true );
		COConfigurationManager.removeParameter( DownloadControlBTDefaults.CFG_SEQUENTIAL_BLOCKS );
		assertThat( DownloadControlBTDefaults.isSequentialBlocksEnabled()).isTrue();
		COConfigurationManager.setParameter( DownloadControlBTDefaults.CFG_SEQUENTIAL_BLOCKS, false );
		assertThat( DownloadControlBTDefaults.isSequentialBlocksEnabled()).isFalse();
	}

	@Test
	public void
	transferMigrationChangesOnlyOldIsolatedOrFactoryDefaultsOnce()
	{
		DownloadControlBTDefaults.TransferMigration fromOld =
			DownloadControlBTDefaults.planTransferMigration(
				false, true, 80, true, 200, true, 500, false, 0, 0 );
		assertThat( fromOld.changed ).isTrue();
		assertThat( fromOld.autoAdjust ).isFalse();
		assertThat( fromOld.maxUploads ).isEqualTo( 80 );
		assertThat( fromOld.seedingUploadSlotsEnabled ).isFalse();
		assertThat( fromOld.maxPeersPerTorrent ).isEqualTo( 200 );
		assertThat( fromOld.seedingPeersEnabled ).isFalse();
		assertThat( fromOld.maxPeersTotal ).isEqualTo( 500 );
		assertThat( fromOld.biasUpload ).isFalse();
		assertThat( fromOld.maxUploadSpeedKBs ).isEqualTo( 0 );
		assertThat( fromOld.maxDownloadSpeedKBs ).isEqualTo( 0 );

		// Factory Max Uploads is 4; migrate that leftover to the isolated 80.
		DownloadControlBTDefaults.TransferMigration fromFactory =
			DownloadControlBTDefaults.planTransferMigration(
				false, true, 4, true, 200, true, 500, true, 0, 0 );
		assertThat( fromFactory.maxUploads ).isEqualTo( 80 );
		assertThat( fromFactory.biasUpload ).isFalse();
		assertThat( fromFactory.maxUploadSpeedKBs ).isEqualTo( 0 );
		assertThat( fromFactory.maxDownloadSpeedKBs ).isEqualTo( 0 );

		DownloadControlBTDefaults.TransferMigration userKept =
			DownloadControlBTDefaults.planTransferMigration(
				false, false, 100, false, 200, false, 500, false, 250, 1000 );
		assertThat( userKept.maxUploads ).isEqualTo( 100 );
		assertThat( userKept.seedingUploadSlotsEnabled ).isFalse();
		assertThat( userKept.autoAdjust ).isFalse();
		assertThat( userKept.maxUploadSpeedKBs ).isEqualTo( 250 );
		assertThat( userKept.maxDownloadSpeedKBs ).isEqualTo( 1000 );

		DownloadControlBTDefaults.TransferMigration already =
			DownloadControlBTDefaults.planTransferMigration(
				true, true, 80, true, 200, true, 500, true, 0, 0 );
		assertThat( already.changed ).isFalse();
		assertThat( already.maxUploads ).isEqualTo( 80 );
		assertThat( already.autoAdjust ).isTrue();
	}

	@Test
	public void
	inPlaceAllocationIsUsedForRunningDownloadsOnly()
	{
		assertThat( DownloadControlBTDefaults.shouldAllocateWithoutRestart( DownloadManager.STATE_DOWNLOADING )).isTrue();
		assertThat( DownloadControlBTDefaults.shouldAllocateWithoutRestart( DownloadManager.STATE_SEEDING )).isTrue();
		assertThat( DownloadControlBTDefaults.shouldAllocateWithoutRestart( DownloadManager.STATE_READY )).isTrue();
		assertThat( DownloadControlBTDefaults.shouldAllocateWithoutRestart( DownloadManager.STATE_STOPPED )).isFalse();
		assertThat( DownloadControlBTDefaults.shouldAllocateWithoutRestart( DownloadManager.STATE_ERROR )).isFalse();
	}

	@Test
	public void
	lowCompletionBanDefaultsToAllPeersOnAllTorrents()
	{
		int swarm = DownloadControlBTLowCompletionBan.swarmSize( 20, 120 );
		assertThat( swarm ).isEqualTo( 120 );

		// Default: no swarm filter. 2 of 100 pieces is 2% (< 3%), past grace, no payload required.
		assertThat( DownloadControlBTLowCompletionBan.shouldBan(
			true, 3, 10, false, true, 2, 100, 3, false, 61_000, 60_000 )).isTrue();

		// New leecher at 0% we have never sent or received payload with is also banned.
		assertThat( DownloadControlBTLowCompletionBan.shouldBan(
			true, 3, 10, false, true, 0, 100, 3, false, 61_000, 60_000 )).isTrue();

		// Optional swarm-size filter: not enough seeds+peers.
		assertThat( DownloadControlBTLowCompletionBan.shouldBan(
			true, 3, 10, true, true, 0, 100, 3, false, 61_000, 60_000 )).isFalse();

		// Same peer on a torrent that meets N=10.
		assertThat( DownloadControlBTLowCompletionBan.shouldBan(
			true, 12, 10, true, true, 0, 100, 3, false, 61_000, 60_000 )).isTrue();

		// No bitfield yet, even after grace: not treated as 0%.
		assertThat( DownloadControlBTLowCompletionBan.shouldBan(
			true, 12, 10, false, false, 0, 100, 3, false, 61_000, 60_000 )).isFalse();

		// Peer that never sends a bitfield stays unbanned by this rule.
		assertThat( DownloadControlBTLowCompletionBan.shouldBan(
			true, 12, 10, false, false, 0, 100, 3, false, 3_600_000, 60_000 )).isFalse();

		// Seed (100%).
		assertThat( DownloadControlBTLowCompletionBan.shouldBan(
			true, 12, 10, false, true, 100, 100, 3, true, 61_000, 60_000 )).isFalse();

		// Exactly 3% is not "less than 3%".
		assertThat( DownloadControlBTLowCompletionBan.belowPercent( 3, 100, 3 )).isFalse();
		assertThat( DownloadControlBTLowCompletionBan.belowPercent( 2, 100, 3 )).isTrue();

		// Still in the grace period.
		assertThat( DownloadControlBTLowCompletionBan.shouldBan(
			true, 12, 10, false, true, 0, 100, 3, false, 10_000, 60_000 )).isFalse();
	}

	@Test
	public void
	skippedCompactFilesArePreservedInDlcbtProfiles()
	{
		COConfigurationManager.removeParameter( DownloadControlBTDefaults.CFG_PROFILE );
		assertThat( DownloadControlBTDefaults.shouldPreserveSkippedFiles()).isFalse();
		assertThat( DownloadControlBTDefaults.shouldDeleteCompactFileAfterSkip()).isTrue();
		COConfigurationManager.setParameter( DownloadControlBTDefaults.CFG_PROFILE, true );
		assertThat( DownloadControlBTDefaults.shouldPreserveSkippedFiles()).isTrue();
		assertThat( DownloadControlBTDefaults.shouldDeleteCompactFileAfterSkip()).isFalse();
	}

	@Test
	public void
	rerequestAgeFilterAndLastBlockCadence()
	{
		assertThat( DownloadControlBTRerequest.outstandingLongEnough( -1, 0 )).isTrue();
		assertThat( DownloadControlBTRerequest.outstandingLongEnough( 100, 2000 )).isFalse();
		assertThat( DownloadControlBTRerequest.outstandingLongEnough( 2000, 2000 )).isTrue();
		assertThat( DownloadControlBTRerequest.isLastMissingBlocks( 0 )).isFalse();
		assertThat( DownloadControlBTRerequest.isLastMissingBlocks( 1 )).isTrue();
		assertThat( DownloadControlBTRerequest.isLastMissingBlocks( 2 )).isTrue();
		assertThat( DownloadControlBTRerequest.isLastMissingBlocks( 3 )).isFalse();

		DownloadControlBTRerequest s = new DownloadControlBTRerequest();
		boolean[] outstanding = new boolean[] { false, true };
		s.noteOutstanding( 7, outstanding, 1000 );
		assertThat( s.trackedAgeMs( 1, 6000 )).isEqualTo( 5000 );
		assertThat( s.oldestTrackedAgeMs( outstanding, 6000 )).isEqualTo( 5000 );

		assertThat( s.lastBlockDue( 7, 6000, true, 5000, 5000 )).isTrue();
		assertThat( s.lastBlockDue( 7, 7000, true, 6000, 5000 )).isFalse();
		assertThat( s.lastBlockDue( 7, 11000, true, 10000, 5000 )).isTrue();
		assertThat( s.lastBlockDue( 7, 20000, false, 19000, 5000 )).isFalse();

		DownloadControlBTRerequest interval = new DownloadControlBTRerequest();
		assertThat( interval.due( 1, 0, true, 3000 )).isTrue();
		assertThat( interval.due( 1, 2999, true, 3000 )).isFalse();
		assertThat( interval.due( 1, 3000, true, 3000 )).isTrue();
	}

	@Test
	public void
	optionsPagesStillBuildWithNewControls()
	{
		COConfigurationManager.setParameter( DownloadControlBTDefaults.CFG_PROFILE, true );
		ConfigSectionDownloadControlBT main = new ConfigSectionDownloadControlBT();
		main.build();
		assertThat( main.getParamArray().length ).isGreaterThan( 5 );

		ConfigSectionDownloadControlBTRules rules = new ConfigSectionDownloadControlBTRules();
		rules.build();
		assertThat( rules.getParamArray().length ).isGreaterThan( 20 );
	}
}
