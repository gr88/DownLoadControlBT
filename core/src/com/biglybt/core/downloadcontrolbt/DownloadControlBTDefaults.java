/*
 * Copyright (C) 2026 DownLoadControlBT experiment contributors
 *
 * This program is free software; you can redistribute it and/or
 * modify it under the terms of the GNU General Public License
 * as published by the Free Software Foundation; either version 2
 * of the License, or (at your option) any later version.
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 * You should have received a copy of the GNU General Public License
 * along with this program; if not, write to the Free Software
 * Foundation, Inc., 59 Temple Place - Suite 330, Boston, MA  02111-1307, USA.
 *
 */

package com.biglybt.core.downloadcontrolbt;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Isolated-profile defaults and parsers that do not require a live
 * DownloadManager. Regular BiglyBT config is unaffected unless the
 * isolated profile flag is turned on.
 */
public final class DownloadControlBTDefaults
{
	public static final String CFG_PROFILE = "dlcbt.profile.enabled";
	public static final String CFG_AUTO_QUEUE_DEFAULT = "dlcbt.auto.queue.default";
	public static final String CFG_DEFAULT_FORCE_START = "dlcbt.default.force.start";
	public static final String CFG_ALWAYS_SHOW_FORCE_START = "Always Show Force Start";
	public static final String CFG_SCHEDULE_LINES = "speed.limit.handler.schedule.lines";
	public static final String CFG_ADD_OPENOPTIONS = "ui.addtorrent.openoptions";
	public static final String CFG_ADD_OPENOPTIONS_ALWAYS = "always";
	public static final String CFG_DEFAULT_STOPPED = "Default Start Torrents Stopped";
	// Nov 20 settings (Options page + isolated defaults)
	public static final String CFG_RAREST_ONLY = "dlcbt.upload.rarestonly";
	public static final String CFG_AUTOFIT_SECONDS = "dlcbt.table.autofit.seconds";
	public static final int DEFAULT_AUTOFIT_SECONDS = 360;
	/** Master switch for periodic auto-fit; default off. Seconds kept when re-enabled. */
	public static final String CFG_AUTOFIT_ENABLED = "dlcbt.table.autofit.enabled";
	public static final boolean DEFAULT_AUTOFIT_ENABLED = false;
	/** Request blocks of the active piece in ascending offset order (default on). */
	public static final String CFG_SEQUENTIAL_BLOCKS = "dlcbt.blocks.sequential";
	public static final boolean DEFAULT_SEQUENTIAL_BLOCKS = true;
	public static final String CFG_LISTEN_PORTS_V1 = "dlcbt.listen.ports.v1";
	public static final String CFG_ALLPEERS_V1 = "dlcbt.allpeers.visible.v1";
	public static final String CFG_LIBRARY_COMPLETE_COLS_V1 = "dlcbt.library.complete.columns.v1";
	public static final String CFG_OTO_WIDTHS_V1 = "dlcbt.oto.column.widths.v1";
	public static final String FLAG_DEFAULTS_V1 = "dlcbt.defaults.v20261120";
	/** One-shot Nov 29 transfer-default migration (old isolated values only). */
	public static final String FLAG_DEFAULTS_V20261129 = "dlcbt.defaults.v20261129";
	public static final int DEFAULT_LISTEN_PORT = 26981;

	public static final String CFG_AUTO_ADJUST_TRANSFER = "Auto Adjust Transfer Defaults";
	public static final String CFG_MAX_UPLOADS = "Max Uploads";
	public static final String CFG_MAX_UPLOADS_SEEDING = "Max Uploads Seeding";
	public static final String CFG_ENABLE_SEEDING_MAX_UPLOADS = "enable.seedingonly.maxuploads";
	public static final String CFG_MAX_PEERS_PER_TORRENT = "Max.Peer.Connections.Per.Torrent";
	public static final String CFG_MAX_PEERS_PER_TORRENT_SEEDING = "Max.Peer.Connections.Per.Torrent.When.Seeding";
	public static final String CFG_MAX_PEERS_PER_TORRENT_SEEDING_ENABLE = "Max.Peer.Connections.Per.Torrent.When.Seeding.Enable";
	public static final String CFG_MAX_PEERS_TOTAL = "Max.Peer.Connections.Total";
	public static final String CFG_BIAS_UPLOAD = "Bias Upload Enable";

	public static final String CFG_MAX_UPLOAD_SPEED_KBS = "Max Upload Speed KBs";
	public static final String CFG_MAX_UPLOAD_SPEED_SEEDING_KBS = "Max Upload Speed Seeding KBs";
	public static final String CFG_MAX_DOWNLOAD_SPEED_KBS = "Max Download Speed KBs";

	/** Isolated / factory values used as the "old value" for the safe once-migration. */
	public static final int ISOLATED_MAX_UPLOADS = 80;
	public static final int FACTORY_MAX_UPLOADS = 4;
	public static final int ISOLATED_MAX_PEERS_PER_TORRENT = 200;
	public static final int ISOLATED_MAX_PEERS_TOTAL = 500;
	public static final int ISOLATED_GLOBAL_RATE_KBS = 0;
	public static final int FACTORY_GLOBAL_RATE_KBS = 0;


	public static final String SCHEDULE_UP = "peer_set UpPeers=All,peer_up=25.1k";
	public static final String SCHEDULE_DOWN = "peer_set DownPeers=All,peer_down=251.1k";

	public static final String COL_ORDER = "#";
	public static final String COL_PLAY_NOW = "TorrentStream";
	public static final String COL_SUBSCRIBE = "azsubs.ui.column.subs";
	public static final String COL_HEALTH = "health";
	public static final String COL_COMMENT_ICON = "commenticon";
	public static final String COL_SEEDING_RANK = "SeedingRank";

	public static final int STARTMODE_QUEUED = 0;
	public static final int STARTMODE_STOPPED = 1;
	public static final int STARTMODE_FORCESTARTED = 3;

	private static final Set<String> HIDDEN_LIBRARY_COLUMNS = new HashSet<>(Arrays.asList(
		COL_ORDER,
		COL_PLAY_NOW,
		COL_SUBSCRIBE,
		COL_HEALTH,
		COL_COMMENT_ICON,
		COL_SEEDING_RANK
	));

	private DownloadControlBTDefaults()
	{
	}

	public static boolean
	isHiddenDefaultLibraryColumn(
		String		id )
	{
		return id != null && HIDDEN_LIBRARY_COLUMNS.contains( id );
	}

	public static String[]
	applyHiddenDefaultLibraryColumns(
		String[]		defaults )
	{
		if ( defaults == null ){
			return new String[0];
		}
		List<String> out = new ArrayList<>( defaults.length );
		for ( String id: defaults ){
			if ( !isHiddenDefaultLibraryColumn( id )){
				out.add( id );
			}
		}
		return out.toArray( new String[0] );
	}

	public static boolean
	shouldSeedSchedule(
		List<?>		existing )
	{
		if ( existing == null || existing.isEmpty()){
			return true;
		}
		for ( Object raw: existing ){
			if ( raw == null ){
				continue;
			}
			String line;
			if ( raw instanceof byte[] ){
				line = new String((byte[])raw, StandardCharsets.UTF_8 );
			}else{
				line = String.valueOf( raw );
			}
			if ( line.trim().length() > 0 ){
				return false;
			}
		}
		return true;
	}

	public static List<String>
	defaultScheduleLines()
	{
		return Arrays.asList( SCHEDULE_UP, SCHEDULE_DOWN );
	}

	/**
	 * Isolated add-mode default: Force Started, unless the user explicitly
	 * chose "start torrents stopped". Does not change the meaning of Force
	 * Start itself.
	 */
	public static int
	resolveDefaultStartMode(
		boolean		startStopped,
		boolean		forceStartDefault )
	{
		if ( startStopped ){
			return STARTMODE_STOPPED;
		}
		if ( forceStartDefault ){
			return STARTMODE_FORCESTARTED;
		}
		return STARTMODE_QUEUED;
	}

	private static volatile boolean stickyDirectoryListenersRegistered;

	/**
	 * When the user changes the default download folder or default .torrent
	 * save folder in Options, clear stale file-dialog remembered paths so
	 * TorrentOpener / OpenTorrentOptions immediately follow the saved value.
	 */
	public static void
	registerStickyDirectoryListeners()
	{
		if ( stickyDirectoryListenersRegistered || !DownloadControlBT.isProfileEnabled()){
			return;
		}
		stickyDirectoryListenersRegistered = true;
		try{
			com.biglybt.core.config.COConfigurationManager.addParameterListener(
				"Default save path",
				name -> clearStaleFilterDir( "previous.filter.dir.data" ));
			com.biglybt.core.config.COConfigurationManager.addParameterListener(
				"General_sDefaultTorrent_Directory",
				name -> clearStaleFilterDir( "previous.filter.dir.torrent" ));
		}catch( Throwable ignored ){
		}
	}

	public static void
	clearStaleFilterDir(
		String		key )
	{
		try{
			String existing = com.biglybt.core.config.COConfigurationManager.getStringParameter( key, "" );
			if ( existing != null && existing.length() > 0 ){
				com.biglybt.core.config.COConfigurationManager.setParameter( key, "" );
			}
		}catch( Throwable ignored ){
		}
	}

	private static final Set<String> PIECES_GRAPHIC_COLUMN_IDS = new HashSet<>(Arrays.asList(
		"pieces",
		"blocks",
		"completion",
		"ProgressETA",
		"fileavailability"
	));

	public static boolean
	isPiecesTypeGraphicColumnName( String name )
	{
		if ( name == null ){
			return false;
		}
		if ( PIECES_GRAPHIC_COLUMN_IDS.contains( name )){
			return true;
		}
		String lower = name.toLowerCase( java.util.Locale.ROOT );
		return lower.contains( "piece" ) || lower.contains( "progress" ) || lower.contains( "graph" );
	}

	/**
	 * Size Pieces-type graphical columns to ~15% of app window width (clamped
	 * to 10-20%, minimum 120 px, max 480 px, never narrower than min/header).
	 */
	public static int
	computeGraphicalColumnWidth( int appWidth, int minWidth, int headerWidth )
	{
		int basis = appWidth > 0 ? appWidth : 1000;
		int target = ( basis * 15 ) / 100;
		int lo = Math.max( 120, ( basis * 10 ) / 100 );
		int hi = Math.min( 480, Math.max( lo, ( basis * 20 ) / 100 ));
		int clamped = Math.max( lo, Math.min( hi, target ));
		return Math.max( clamped, Math.max( minWidth, headerWidth ));
	}
	public static boolean
	isAutofitEnabled(
		boolean		profileEnabled,
		boolean		enabledFlag,
		int			seconds )
	{
		return profileEnabled && enabledFlag && seconds > 0;
	}

	public static boolean
	isSequentialBlocksEnabled()
	{
		try{
			return DownloadControlBT.isProfileEnabled()
				&& com.biglybt.core.config.COConfigurationManager.getBooleanParameter(
					CFG_SEQUENTIAL_BLOCKS, DEFAULT_SEQUENTIAL_BLOCKS );
		}catch( Throwable t ){
			return DownloadControlBT.isProfileEnabled() && DEFAULT_SEQUENTIAL_BLOCKS;
		}
	}

	/**
	 * In a DLCBT isolated profile, skipped / Do Not Download files must not
	 * be deleted when skip state changes (including compact start/end stubs
	 * that share no pieces with a file still being downloaded).
	 */
	public static boolean
	shouldPreserveSkippedFiles()
	{
		try{
			return DownloadControlBT.isProfileEnabled();
		}catch( Throwable t ){
			return false;
		}
	}

	/** Opposite of {@link #shouldPreserveSkippedFiles()} for the compact-file delete path. */
	public static boolean
	shouldDeleteCompactFileAfterSkip()
	{
		return !shouldPreserveSkippedFiles();
	}

	/**
	 * Replace {@code current} with {@code newValue} only when it still equals
	 * the previous isolated (or factory) default, so a user's later choice is kept.
	 */
	public static int
	migrateIfOldDefault(
		int		current,
		int		oldDefault,
		int		newValue )
	{
		return current == oldDefault ? newValue : current;
	}

	public static boolean
	migrateIfOldDefault(
		boolean		current,
		boolean		oldDefault,
		boolean		newValue )
	{
		return current == oldDefault ? newValue : current;
	}

	/**
	 * Snapshot of a one-shot Nov 29 transfer-default migration. Does not
	 * write config; the caller applies the values and then sets
	 * {@link #FLAG_DEFAULTS_V20261129}.
	 */
	public static final class TransferMigration
	{
		public final boolean autoAdjust;
		public final int maxUploads;
		public final boolean seedingUploadSlotsEnabled;
		public final int maxPeersPerTorrent;
		public final boolean seedingPeersEnabled;
		public final int maxPeersTotal;
		public final boolean biasUpload;
		public final int maxUploadSpeedKBs;
		public final int maxDownloadSpeedKBs;
		public final boolean changed;

		public TransferMigration(
			boolean		autoAdjust,
			int			maxUploads,
			boolean		seedingUploadSlotsEnabled,
			int			maxPeersPerTorrent,
			boolean		seedingPeersEnabled,
			int			maxPeersTotal,
			boolean		biasUpload,
			int			maxUploadSpeedKBs,
			int			maxDownloadSpeedKBs,
			boolean		changed )
		{
			this.autoAdjust = autoAdjust;
			this.maxUploads = maxUploads;
			this.seedingUploadSlotsEnabled = seedingUploadSlotsEnabled;
			this.maxPeersPerTorrent = maxPeersPerTorrent;
			this.seedingPeersEnabled = seedingPeersEnabled;
			this.maxPeersTotal = maxPeersTotal;
			this.biasUpload = biasUpload;
			this.maxUploadSpeedKBs = maxUploadSpeedKBs;
			this.maxDownloadSpeedKBs = maxDownloadSpeedKBs;
			this.changed = changed;
		}
	}

	/**
	 * @param alreadyMigrated if the one-shot flag is already set, values are returned unchanged
	 */
	public static TransferMigration
	planTransferMigration(
		boolean		alreadyMigrated,
		boolean		autoAdjust,
		int			maxUploads,
		boolean		seedingUploadSlotsEnabled,
		int			maxPeersPerTorrent,
		boolean		seedingPeersEnabled,
		int			maxPeersTotal,
		boolean		biasUpload,
		int			maxUploadSpeedKBs,
		int			maxDownloadSpeedKBs )
	{
		if ( alreadyMigrated ){
			return new TransferMigration(
				autoAdjust, maxUploads, seedingUploadSlotsEnabled,
				maxPeersPerTorrent, seedingPeersEnabled, maxPeersTotal,
				biasUpload, maxUploadSpeedKBs, maxDownloadSpeedKBs, false );
		}
		boolean newAuto = migrateIfOldDefault( autoAdjust, true, false );
		// Keep the isolated default of 80; only replace the factory default of 4.
		// Do not migrate 80 -> 40 (that plan was withdrawn before any release).
		int newUploads = migrateIfOldDefault( maxUploads, FACTORY_MAX_UPLOADS, ISOLATED_MAX_UPLOADS );
		boolean newSeedSlots = migrateIfOldDefault( seedingUploadSlotsEnabled, true, false );
		int newPeers = migrateIfOldDefault( maxPeersPerTorrent, ISOLATED_MAX_PEERS_PER_TORRENT, ISOLATED_MAX_PEERS_PER_TORRENT );
		boolean newSeedPeers = migrateIfOldDefault( seedingPeersEnabled, true, false );
		int newTotal = migrateIfOldDefault( maxPeersTotal, ISOLATED_MAX_PEERS_TOTAL, ISOLATED_MAX_PEERS_TOTAL );
		boolean newBias = migrateIfOldDefault( biasUpload, true, false );
		int newUpKbs = migrateIfOldDefault( maxUploadSpeedKBs, FACTORY_GLOBAL_RATE_KBS, ISOLATED_GLOBAL_RATE_KBS );
		int newDownKbs = migrateIfOldDefault( maxDownloadSpeedKBs, FACTORY_GLOBAL_RATE_KBS, ISOLATED_GLOBAL_RATE_KBS );
		boolean changed = newAuto != autoAdjust
			|| newUploads != maxUploads
			|| newSeedSlots != seedingUploadSlotsEnabled
			|| newPeers != maxPeersPerTorrent
			|| newSeedPeers != seedingPeersEnabled
			|| newTotal != maxPeersTotal
			|| newBias != biasUpload
			|| newUpKbs != maxUploadSpeedKBs
			|| newDownKbs != maxDownloadSpeedKBs;
		return new TransferMigration(
			newAuto, newUploads, newSeedSlots, newPeers, newSeedPeers, newTotal,
			newBias, newUpKbs, newDownKbs, changed );
	}

	/**
	 * Allocate a newly un-skipped file without pause/resume when the torrent
	 * is already running, so existing peers and the active piece keep going.
	 */
	public static boolean
	shouldAllocateWithoutRestart(
		int		downloadState )
	{
		return downloadState == com.biglybt.core.download.DownloadManager.STATE_DOWNLOADING
			|| downloadState == com.biglybt.core.download.DownloadManager.STATE_SEEDING
			|| downloadState == com.biglybt.core.download.DownloadManager.STATE_READY
			|| downloadState == com.biglybt.core.download.DownloadManager.STATE_WAITING
			|| downloadState == com.biglybt.core.download.DownloadManager.STATE_QUEUED
			|| downloadState == com.biglybt.core.download.DownloadManager.STATE_ALLOCATING
			|| downloadState == com.biglybt.core.download.DownloadManager.STATE_CHECKING;
	}

	private static final java.util.concurrent.CopyOnWriteArrayList<Runnable> resetColumnWidthListeners =
		new java.util.concurrent.CopyOnWriteArrayList<>();

	/**
	 * One-shot: if previous values are still the old isolated or factory
	 * defaults, write the Nov 29 transfer defaults and set the flag.
	 * User-changed values are left alone.
	 */
	public static TransferMigration
	applyConfiguredTransferMigration()
	{
		try{
			boolean already = com.biglybt.core.config.COConfigurationManager.getBooleanParameter(
				FLAG_DEFAULTS_V20261129, false );
			boolean autoAdjust = com.biglybt.core.config.COConfigurationManager.getBooleanParameter(
				CFG_AUTO_ADJUST_TRANSFER, true );
			int maxUploads = com.biglybt.core.config.COConfigurationManager.getIntParameter(
				CFG_MAX_UPLOADS, ISOLATED_MAX_UPLOADS );
			boolean seedSlots = com.biglybt.core.config.COConfigurationManager.getBooleanParameter(
				CFG_ENABLE_SEEDING_MAX_UPLOADS, true );
			int peers = com.biglybt.core.config.COConfigurationManager.getIntParameter(
				CFG_MAX_PEERS_PER_TORRENT, ISOLATED_MAX_PEERS_PER_TORRENT );
			boolean seedPeers = com.biglybt.core.config.COConfigurationManager.getBooleanParameter(
				CFG_MAX_PEERS_PER_TORRENT_SEEDING_ENABLE, true );
			int total = com.biglybt.core.config.COConfigurationManager.getIntParameter(
				CFG_MAX_PEERS_TOTAL, ISOLATED_MAX_PEERS_TOTAL );
			boolean bias = com.biglybt.core.config.COConfigurationManager.getBooleanParameter(
				CFG_BIAS_UPLOAD, true );
			int upKbs = com.biglybt.core.config.COConfigurationManager.getIntParameter(
				CFG_MAX_UPLOAD_SPEED_KBS, FACTORY_GLOBAL_RATE_KBS );
			int downKbs = com.biglybt.core.config.COConfigurationManager.getIntParameter(
				CFG_MAX_DOWNLOAD_SPEED_KBS, FACTORY_GLOBAL_RATE_KBS );
			TransferMigration plan = planTransferMigration(
				already, autoAdjust, maxUploads, seedSlots, peers, seedPeers, total, bias,
				upKbs, downKbs );
			if ( !already ){
				if ( plan.changed ){
					com.biglybt.core.config.COConfigurationManager.setParameter( CFG_AUTO_ADJUST_TRANSFER, plan.autoAdjust );
					com.biglybt.core.config.COConfigurationManager.setParameter( CFG_MAX_UPLOADS, plan.maxUploads );
					com.biglybt.core.config.COConfigurationManager.setParameter( CFG_ENABLE_SEEDING_MAX_UPLOADS, plan.seedingUploadSlotsEnabled );
					com.biglybt.core.config.COConfigurationManager.setParameter( CFG_MAX_PEERS_PER_TORRENT, plan.maxPeersPerTorrent );
					com.biglybt.core.config.COConfigurationManager.setParameter( CFG_MAX_PEERS_PER_TORRENT_SEEDING_ENABLE, plan.seedingPeersEnabled );
					com.biglybt.core.config.COConfigurationManager.setParameter( CFG_MAX_PEERS_TOTAL, plan.maxPeersTotal );
					com.biglybt.core.config.COConfigurationManager.setParameter( CFG_BIAS_UPLOAD, plan.biasUpload );
					com.biglybt.core.config.COConfigurationManager.setParameter( CFG_MAX_UPLOAD_SPEED_KBS, plan.maxUploadSpeedKBs );
					com.biglybt.core.config.COConfigurationManager.setParameter( CFG_MAX_DOWNLOAD_SPEED_KBS, plan.maxDownloadSpeedKBs );
					if ( upKbs == FACTORY_GLOBAL_RATE_KBS ){
						com.biglybt.core.config.COConfigurationManager.setParameter(
							CFG_MAX_UPLOAD_SPEED_SEEDING_KBS, ISOLATED_GLOBAL_RATE_KBS );
					}
				}
				com.biglybt.core.config.COConfigurationManager.setParameter( FLAG_DEFAULTS_V20261129, true );
			}
			return plan;
		}catch( Throwable t ){
			return new TransferMigration( false, ISOLATED_MAX_UPLOADS, false,
				ISOLATED_MAX_PEERS_PER_TORRENT, false, ISOLATED_MAX_PEERS_TOTAL, false,
				ISOLATED_GLOBAL_RATE_KBS, ISOLATED_GLOBAL_RATE_KBS, false );
		}
	}

	/**
	 * Create missing un-skipped files on disk without pausing the torrent.
	 * @return number of files created or already present; -1 if a hard failure occurred
	 */
	public static int
	allocateMissingFilesInPlace(
		java.util.List<com.biglybt.core.disk.DiskManagerFileInfo>	files )
	{
		if ( files == null || files.isEmpty()){
			return 0;
		}
		int done = 0;
		for ( com.biglybt.core.disk.DiskManagerFileInfo file: files ){
			if ( file == null ){
				continue;
			}
			try{
				java.io.File f = file.getFile( true );
				if ( f == null ){
					continue;
				}
				if ( f.exists()){
					done++;
					continue;
				}
				java.io.File parent = f.getParentFile();
				if ( parent != null && !parent.exists() && !parent.mkdirs() && !parent.exists()){
					return -1;
				}
				java.io.RandomAccessFile raf = new java.io.RandomAccessFile( f, "rw" );
				try{
					long length = file.getLength();
					if ( length > 0 && raf.length() < length ){
						raf.setLength( length );
					}
				}finally{
					raf.close();
				}
				done++;
			}catch( Throwable t ){
				return -1;
			}
		}
		return done;
	}

	public static void
	addResetColumnWidthsListener(
		Runnable		listener )
	{
		if ( listener != null ){
			resetColumnWidthListeners.add( listener );
		}
	}

	public static void
	requestResetColumnWidths()
	{
		for ( Runnable r: resetColumnWidthListeners ){
			try{
				r.run();
			}catch( Throwable ignored ){
			}
		}
	}

}
