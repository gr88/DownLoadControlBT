/*
 * DownLoadControlBT (unofficial fork experiment). GPL like BiglyBT.
 */
package com.biglybt.core.downloadcontrolbt;

import java.util.concurrent.atomic.AtomicBoolean;

import com.biglybt.core.config.COConfigurationManager;
import com.biglybt.core.internat.MessageText;
import com.biglybt.core.util.AEThread2;
import com.biglybt.pif.ui.UIInputReceiver;
import com.biglybt.ui.mdi.MultipleDocumentInterface;
import com.biglybt.ui.swt.SimpleTextEntryWindow;
import com.biglybt.ui.swt.Utils;
import com.biglybt.ui.swt.views.table.utils.DownloadControlBTTableAutoFit;
import org.eclipse.swt.SWT;
import org.eclipse.swt.widgets.Button;
import org.eclipse.swt.widgets.Composite;
import org.eclipse.swt.widgets.Display;
import org.eclipse.swt.widgets.Tree;
import org.eclipse.swt.widgets.Widget;
import com.biglybt.ui.swt.nat.NATTestHelpers;

/**
 * Post-sidebar startup: open All Peers once if unset, and run the NAT test.
 */
public final class DownloadControlBTUiStartup
{
	private static final AtomicBoolean started = new AtomicBoolean( false );

	private DownloadControlBTUiStartup(){}

	public static void
	afterSideBar( MultipleDocumentInterface mdi )
	{
		if ( !DownloadControlBT.isProfileEnabled()){
			return;
		}
		DownloadControlBTDefaults.registerStickyDirectoryListeners();
		DownloadControlBTDefaults.applyConfiguredTransferMigration();
		if ( !started.compareAndSet( false, true )){
			return;
		}
		DownloadControlBTDefaults.addResetColumnWidthsListener(
			() -> Utils.execSWTThread( DownloadControlBTTableAutoFit::resetAllToDlcbtDefaults ));
		registerGtkCheckRefresh();
		try{
			if ( !COConfigurationManager.getBooleanParameter( DownloadControlBTDefaults.CFG_ALLPEERS_V1, false )){
				if ( mdi != null ){
					mdi.loadEntryByID( MultipleDocumentInterface.SIDEBAR_SECTION_ALLPEERS, false );
				}
				COConfigurationManager.setParameter( DownloadControlBTDefaults.CFG_ALLPEERS_V1, true );
			}
		}catch( Throwable t ){
		}
		new AEThread2( "dlcbt:nat-test", true )
		{
			@Override
			public void
			run()
			{
				runNatTest();
			}
		}.start();
	}

	private static void
	registerGtkCheckRefresh()
	{
		if ( !Utils.isGTK3 ){
			return;
		}
		Utils.execSWTThread( () -> {
			Display display = Utils.getDisplay();
			if ( display == null || display.isDisposed()){
				return;
			}
			org.eclipse.swt.widgets.Listener refresh = e -> {
				Widget w = e.widget;
				if ( w == null || w.isDisposed()){
					return;
				}
				if ( w instanceof Button && (((Button)w).getStyle() & SWT.CHECK) != 0 ){
					Button b = (Button)w;
					try{
						b.setBackground( null );
					}catch( Throwable ignored ){
					}
					b.redraw();
					Composite parent = b.getParent();
					if ( parent != null && !parent.isDisposed()){
						parent.redraw();
					}
					Utils.execSWTThreadLater( 50, () -> {
						if ( !b.isDisposed()){
							b.redraw();
							b.update();
						}
					});
				}else if ( w instanceof Tree && (((Tree)w).getStyle() & SWT.CHECK) != 0 ){
					((Tree)w).redraw();
				}
			};
			display.addFilter( SWT.Selection, refresh );
			display.addFilter( SWT.FocusOut, refresh );
			display.addFilter( SWT.Activate, refresh );
		});
	}

	static void
	runNatTest()
	{
		try{
			int tcp = COConfigurationManager.getIntParameter( "TCP.Listen.Port" );
			int udp = COConfigurationManager.getIntParameter( "UDP.Listen.Port" );
			final AtomicBoolean tcpOk = new AtomicBoolean( false );
			final AtomicBoolean udpOk = new AtomicBoolean( false );
			final AtomicBoolean tcpFail = new AtomicBoolean( false );
			final AtomicBoolean udpFail = new AtomicBoolean( false );
			NATTestHelpers.runTCP( tcp, line -> classify( line, tcpOk, tcpFail ));
			try{
				NATTestHelpers.runUDP( com.biglybt.core.CoreFactory.getSingleton(), udp,
					line -> classify( line, udpOk, udpFail ));
			}catch( Throwable t ){
				udpFail.set( true );
			}
			if ( tcpOk.get() || udpOk.get()){
				return;
			}
			if ( !( tcpFail.get() && udpFail.get())){
				return;
			}
			Utils.execSWTThread( () -> promptForPort( tcp ));
		}catch( Throwable t ){
			// never fail startup
		}
	}

	static void
	classify( String line, AtomicBoolean ok, AtomicBoolean fail )
	{
		if ( line == null ){
			return;
		}
		try{
			if ( line.contains( MessageText.getString( "configureWizard.nat.ok" ))){
				ok.set( true );
			}
			if ( line.contains( MessageText.getString( "configureWizard.nat.ko" ))){
				fail.set( true );
			}
		}catch( Throwable ignored ){
		}
	}

	private static void
	promptForPort( int current )
	{
		try{
			SimpleTextEntryWindow entry = new SimpleTextEntryWindow(
				"ConfigView.section.dlcbt.nat.popup.title",
				"ConfigView.section.dlcbt.nat.popup.text" );
			entry.setPreenteredText( String.valueOf( current ), false );
			entry.prompt( (UIInputReceiver receiver) -> {
				if ( receiver == null || !receiver.hasSubmittedInput()){
					return;
				}
				try{
					int port = Integer.parseInt( receiver.getSubmittedInput().trim());
					if ( port < 1 || port > 65535 ){
						return;
					}
					COConfigurationManager.setParameter( "TCP.Listen.Port", port );
					COConfigurationManager.setParameter( "UDP.Listen.Port", port );
					COConfigurationManager.setParameter( "UDP.NonData.Listen.Port", port );
					COConfigurationManager.setParameter( DownloadControlBTDefaults.CFG_LISTEN_PORTS_V1, true );
					COConfigurationManager.save();
				}catch( Throwable ignored ){
				}
			});
		}catch( Throwable ignored ){
		}
	}
}
