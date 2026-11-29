/*
 * DownLoadControlBT (unofficial fork experiment). GPL like BiglyBT.
 */
package com.biglybt.ui.config;

import com.biglybt.core.downloadcontrolbt.DownloadControlBT;
import com.biglybt.core.downloadcontrolbt.DownloadControlBTDefaults;
import com.biglybt.core.downloadcontrolbt.DownloadControlBTRerequest;
import com.biglybt.pif.ui.config.ConfigSection;
import com.biglybt.pifimpl.local.ui.config.BooleanParameterImpl;
import com.biglybt.pifimpl.local.ui.config.IntParameterImpl;
import com.biglybt.pifimpl.local.ui.config.LabelParameterImpl;

public class ConfigSectionDownloadControlBT
	extends ConfigSectionImpl
{
	public static final String SECTION_ID = "dlcbt";

	public ConfigSectionDownloadControlBT()
	{
		super( SECTION_ID, ConfigSection.SECTION_ROOT );
	}

	@Override
	public void
	build()
	{
		if ( !DownloadControlBT.isProfileEnabled()){
			return;
		}
		BooleanParameterImpl rarest = new BooleanParameterImpl(
			DownloadControlBTDefaults.CFG_RAREST_ONLY,
			"ConfigView.section.dlcbt.rarestonly" );
		add( rarest );

		BooleanParameterImpl seqBlocks = new BooleanParameterImpl(
			DownloadControlBTDefaults.CFG_SEQUENTIAL_BLOCKS,
			"ConfigView.section.dlcbt.sequential.blocks" );
		add( seqBlocks );
		add( new LabelParameterImpl( "ConfigView.section.dlcbt.sequential.blocks.desc" ));

		BooleanParameterImpl rerequestOn = new BooleanParameterImpl(
			DownloadControlBTRerequest.CFG_ENABLED,
			"ConfigView.section.dlcbt.rerequest.enabled" );
		add( rerequestOn );

		IntParameterImpl rerequestSec = new IntParameterImpl(
			DownloadControlBTRerequest.CFG_SECONDS,
			"ConfigView.section.dlcbt.rerequest.seconds",
			0, 3600 );
		add( rerequestSec );

		IntParameterImpl rerequestMin = new IntParameterImpl(
			DownloadControlBTRerequest.CFG_MIN_OUTSTANDING_SECONDS,
			"ConfigView.section.dlcbt.rerequest.minoutstanding",
			0, 3600 );
		add( rerequestMin );
		rerequestOn.addEnabledOnSelection( rerequestSec, rerequestMin );
		add( new LabelParameterImpl( "ConfigView.section.dlcbt.rerequest.desc" ));

		BooleanParameterImpl lastBlockOn = new BooleanParameterImpl(
			DownloadControlBTRerequest.CFG_LAST_BLOCK_ENABLED,
			"ConfigView.section.dlcbt.lastblock.enabled" );
		add( lastBlockOn );

		IntParameterImpl lastBlockSec = new IntParameterImpl(
			DownloadControlBTRerequest.CFG_LAST_BLOCK_SECONDS,
			"ConfigView.section.dlcbt.lastblock.seconds",
			0, 3600 );
		add( lastBlockSec );
		lastBlockOn.addEnabledOnSelection( lastBlockSec );
		add( new LabelParameterImpl( "ConfigView.section.dlcbt.lastblock.desc" ));

		BooleanParameterImpl autofitOn = new BooleanParameterImpl(
			DownloadControlBTDefaults.CFG_AUTOFIT_ENABLED,
			"ConfigView.section.dlcbt.autofit.enabled" );
		add( autofitOn );

		IntParameterImpl autofit = new IntParameterImpl(
			DownloadControlBTDefaults.CFG_AUTOFIT_SECONDS,
			"ConfigView.section.dlcbt.autofit.seconds",
			0, 24 * 60 * 60 );
		add( autofit );
		autofitOn.addEnabledOnSelection( autofit );

		com.biglybt.pifimpl.local.ui.config.ActionParameterImpl resetCols =
			new com.biglybt.pifimpl.local.ui.config.ActionParameterImpl(
				"ConfigView.section.dlcbt.columns.reset.label",
				"ConfigView.section.dlcbt.columns.reset.btn" );
		resetCols.addListener( p -> DownloadControlBTDefaults.requestResetColumnWidths());
		add( resetCols );
		add( new LabelParameterImpl( "ConfigView.section.dlcbt.columns.reset.hint" ));

		add( new LabelParameterImpl( "ConfigView.section.dlcbt.rules.parent_hint" ));
	}
}
