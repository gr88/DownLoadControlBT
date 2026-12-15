/*
 * DownLoadControlBT (unofficial fork experiment). GPL like BiglyBT.
 */
package com.biglybt.core.downloadcontrolbt;

import java.util.HashSet;
import java.util.Locale;
import java.util.Set;

/**
 * Default table-column widths for the isolated profile. Pure arithmetic so
 * tests do not need SWT. Name and Pieces-type graphics are 20% of the app
 * window; very wide text columns (Path, etc.) are capped at 20%; other
 * data columns get a comfortable width (more than one or two characters)
 * and are also capped at 20%.
 */
public final class DownloadControlBTColumnDefaults
{
	public static final int NAME_OR_PIECES_PCT = 20;
	public static final int WIDE_CAP_PCT = 20;
	public static final int COMFORTABLE_MIN_PX = 56;
	public static final int COMFORTABLE_FALLBACK_PX = 80;
	public static final int PIECE_NUMBER_DIGIT_PX = 8;
	public static final int PIECE_NUMBER_PAD_PX = 24;
	public static final int PIECE_NUMBER_MIN_PX = 50;

	private static final Set<String> NAME_COLUMNS = new HashSet<>();
	private static final Set<String> WIDE_TEXT_COLUMNS = new HashSet<>();

	static{
		NAME_COLUMNS.add( "name" );
		NAME_COLUMNS.add( "downloadname" );
		WIDE_TEXT_COLUMNS.add( "path" );
		WIDE_TEXT_COLUMNS.add( "pathname" );
		WIDE_TEXT_COLUMNS.add( "torrentrelpath" );
		WIDE_TEXT_COLUMNS.add( "comment" );
		WIDE_TEXT_COLUMNS.add( "tracker" );
		WIDE_TEXT_COLUMNS.add( "trackername" );
		WIDE_TEXT_COLUMNS.add( "savepath" );
		WIDE_TEXT_COLUMNS.add( "file" );
		WIDE_TEXT_COLUMNS.add( "filename" );
		WIDE_TEXT_COLUMNS.add( "tags" );
		WIDE_TEXT_COLUMNS.add( "category" );
		WIDE_TEXT_COLUMNS.add( "status" );
		WIDE_TEXT_COLUMNS.add( "peerhost" );
		WIDE_TEXT_COLUMNS.add( "ip" );
		WIDE_TEXT_COLUMNS.add( "client" );
	}

	private DownloadControlBTColumnDefaults()
	{
	}

	public static int
	percentOfWidth(
		int		appWidth,
		int		percent )
	{
		int basis = appWidth > 0 ? appWidth : 1000;
		return Math.max( 1, ( basis * Math.max( 0, percent )) / 100 );
	}

	public static int
	capAtPercent(
		int		width,
		int		appWidth,
		int		percent )
	{
		int cap = percentOfWidth( appWidth, percent );
		return Math.min( Math.max( 1, width ), cap );
	}

	/**
	 * Default width in pixels for a column. {@code graphic} is the table
	 * column type flag (true for TYPE_GRAPHIC). {@code pieceCount} is used
	 * only for a pieces-table "#" column; pass {@code -1} when unknown.
	 */
	public static int
	defaultWidthPx(
		String		columnName,
		boolean		graphic,
		int			appWidth,
		int			minWidth,
		int			headerWidth,
		int			pieceCount )
	{
		String name = columnName == null ? "" : columnName;
		String lower = name.toLowerCase( Locale.ROOT );
		int floor = Math.max( 1, Math.max( minWidth, headerWidth ));
		int cap = percentOfWidth( appWidth, WIDE_CAP_PCT );

		if ( "#".equals( name ) || "piecenumber".equals( lower ) || "piece#".equals( lower )){
			return Math.max( floor, computePieceNumberColumnWidth( pieceCount ));
		}

		boolean nameCol = NAME_COLUMNS.contains( lower );
		boolean piecesGraphic = graphic && DownloadControlBTDefaults.isPiecesTypeGraphicColumnName( name );
		if ( nameCol || piecesGraphic || "name".equals( lower )){
			return Math.max( floor, percentOfWidth( appWidth, NAME_OR_PIECES_PCT ));
		}

		if ( WIDE_TEXT_COLUMNS.contains( lower ) || lower.contains( "path" ) || lower.contains( "comment" )){
			return Math.max( floor, cap );
		}

		int comfortable = Math.max( floor, Math.max( COMFORTABLE_MIN_PX, comfortableWidthFor( lower )));
		return Math.min( comfortable, cap );
	}

	public static int
	computePieceNumberColumnWidth(
		int		pieceCount )
	{
		int n = pieceCount > 0 ? pieceCount : 999999;
		int digits = String.valueOf( n ).length();
		return Math.max( PIECE_NUMBER_MIN_PX, digits * PIECE_NUMBER_DIGIT_PX + PIECE_NUMBER_PAD_PX );
	}

	private static int
	comfortableWidthFor(
		String		lower )
	{
		if ( "%".equals( lower ) || "percent".equals( lower ) || lower.endsWith( "percent" )){
			return 64;
		}
		if ( "size".equals( lower ) || "sizebytes".equals( lower ) || "done".equals( lower )
			|| "remaining".equals( lower ) || "uploaded".equals( lower )
			|| "downloaded".equals( lower )){
			return 90;
		}
		if ( "priority".equals( lower ) || "mode".equals( lower ) || "storagetype".equals( lower )){
			return 80;
		}
		if ( "seeds".equals( lower ) || "peers".equals( lower ) || "leechers".equals( lower )
			|| "availability".equals( lower ) || "fileavailability".equals( lower )){
			return 70;
		}
		if ( lower.contains( "speed" ) || lower.contains( "rate" ) || "upspeed".equals( lower )
			|| "downspeed".equals( lower )){
			return 90;
		}
		if ( lower.contains( "eta" ) || lower.contains( "time" )){
			return 80;
		}
		if ( "dlcbt".equals( lower )){
			return 48;
		}
		return COMFORTABLE_FALLBACK_PX;
	}
}
