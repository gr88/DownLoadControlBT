/*
 * DownLoadControlBT (unofficial fork experiment). GPL like BiglyBT.
 */
package com.biglybt.ui.config;

import com.biglybt.core.downloadcontrolbt.DownloadControlBT;
import com.biglybt.core.downloadcontrolbt.DownloadControlBTDefaults;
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
