package com.biglybt.core.downloadcontrolbt;

/** Per-controller cadence for the active piece only; monotonic timestamps. */
public final class DownloadControlBTRerequest {
    public static final String CFG_ENABLED = "dlcbt.rerequest.enabled";
    public static final boolean DEFAULT_ENABLED = true;
    public static final String CFG_SECONDS = "dlcbt.rerequest.seconds";
    /** Current automatic cadence: every 2 seconds while the piece is fully covered. */
    public static final int DEFAULT_SECONDS = 2;
    public static final String CFG_MIN_OUTSTANDING_SECONDS = "dlcbt.rerequest.min.outstanding.seconds";
    /** 0 = current behavior: re-request any still-outstanding block, regardless of age. */
    public static final int DEFAULT_MIN_OUTSTANDING_SECONDS = 0;
    public static final String CFG_LAST_BLOCK_ENABLED = "dlcbt.lastblock.enabled";
    public static final boolean DEFAULT_LAST_BLOCK_ENABLED = true;
    public static final String CFG_LAST_BLOCK_SECONDS = "dlcbt.lastblock.seconds";
    /**
     * Sensible default matching the observed last-block stall. There is no
     * dedicated "wait 5 s for the last block" timer in DLCBT; see
     * PiecePickerImpl.NO_REQUEST_BACKOFF_MAX_MILLIS (unverified as the cause).
     */
    public static final int DEFAULT_LAST_BLOCK_SECONDS = 5;
    /** "Last missing block(s)": remaining undownloaded/unwritten blocks at or below this. */
    public static final int LAST_BLOCK_MAX_REMAINING = 2;
    public static final int DEFAULT_INTERVAL_MS = DEFAULT_SECONDS * 1000;

    private int lastPiece = -1;
    private long lastRequest = Long.MIN_VALUE;
    private int lastBlockPiece = -1;
    private long lastBlockFire = Long.MIN_VALUE;
    private int trackPiece = -1;
    private long[] firstOutstandingMono;

    public static boolean fullyCovered(boolean[] received, boolean[] requested) {
        if (received == null || requested == null || received.length == 0 || received.length != requested.length) return false;
        boolean missing = false;
        for (int i=0; i<received.length; i++) {
            if (!received[i]) { missing = true; if (!requested[i]) return false; }
        }
        return missing; // all data arrived: wait for hash verification, don't rerequest
    }
    public static final class Coverage {
        public final boolean covered, allArrived;
        Coverage(boolean covered, boolean allArrived) { this.covered=covered; this.allArrived=allArrived; }
    }
    /** Include actual peer queues: request marks may already have been cleared by a rerequest. */
    public static Coverage coverage(com.biglybt.core.peer.impl.PEPeerControl control,
            com.biglybt.core.disk.DiskManager disk, com.biglybt.core.peer.PEPiece piece) {
        if (piece == null || piece.getNbBlocks() == 0) return new Coverage(false,false);
        boolean all=true, covered=true;
        java.util.List<com.biglybt.core.peer.PEPeer> peers=null;
        for (int b=0;b<piece.getNbBlocks();b++) {
            if (piece.isDownloaded(b) || piece.isWritten(b)) continue;
            all=false;
            if (piece.isRequested(b)) continue; // includes the picker's block promises
            boolean outstanding=false;
            if (control != null && disk != null) {
                if (peers == null) peers=control.getPeers();
                com.biglybt.core.disk.DiskManagerReadRequest request=disk.createReadRequest(
                    piece.getPieceNumber(),b*com.biglybt.core.disk.DiskManager.BLOCK_SIZE,piece.getBlockSize(b));
                if (peers != null) for (com.biglybt.core.peer.PEPeer peer:peers) {
                    if (peer instanceof com.biglybt.core.peer.impl.PEPeerTransport
                        && ((com.biglybt.core.peer.impl.PEPeerTransport)peer).getRequestIndex(request)>=0) {
                        outstanding=true; break;
                    }
                }
            }
            if (!outstanding) { covered=false; break; }
        }
        return new Coverage(covered && !all,all);
    }

    /** Number of blocks that are not yet downloaded or written. */
    public static int missingBlockCount(com.biglybt.core.peer.PEPiece piece) {
        if (piece == null) return 0;
        int n = 0;
        for (int b = 0; b < piece.getNbBlocks(); b++) {
            if (!piece.isDownloaded(b) && !piece.isWritten(b)) n++;
        }
        return n;
    }

    public static boolean isLastMissingBlocks(int missing) {
        return missing >= 1 && missing <= LAST_BLOCK_MAX_REMAINING;
    }

    /**
     * Start or continue the outstanding-age clock for each still-requested
     * (or still-queued) missing block of the current piece.
     * {@code outstanding[b]} should be true when the block is missing and
     * already requested or sitting in a peer queue.
     */
    public void noteOutstanding(int piece, boolean[] outstanding, long nowMono) {
        if (outstanding == null) return;
        if (piece != trackPiece || firstOutstandingMono == null || firstOutstandingMono.length != outstanding.length) {
            trackPiece = piece;
            firstOutstandingMono = new long[outstanding.length];
            java.util.Arrays.fill(firstOutstandingMono, -1L);
        }
        for (int i = 0; i < outstanding.length; i++) {
            if (!outstanding[i]) {
                firstOutstandingMono[i] = -1L;
            } else if (firstOutstandingMono[i] < 0) {
                firstOutstandingMono[i] = nowMono;
            }
        }
    }

    /** Oldest tracked outstanding age in ms, or -1 if none is known. */
    public long oldestTrackedAgeMs(boolean[] outstanding, long nowMono) {
        if (firstOutstandingMono == null || outstanding == null) return -1;
        long oldest = -1;
        int n = Math.min(firstOutstandingMono.length, outstanding.length);
        for (int i = 0; i < n; i++) {
            if (!outstanding[i] || firstOutstandingMono[i] < 0) continue;
            long age = nowMono - firstOutstandingMono[i];
            if (age < 0) age = 0;
            if (oldest < 0 || age > oldest) oldest = age;
        }
        return oldest;
    }

    /** Tracked age of one block, or -1 if unknown. */
    public long trackedAgeMs(int block, long nowMono) {
        if (firstOutstandingMono == null || block < 0 || block >= firstOutstandingMono.length) return -1;
        if (firstOutstandingMono[block] < 0) return -1;
        long age = nowMono - firstOutstandingMono[block];
        return age < 0 ? 0 : age;
    }

    /**
     * Age-filter: with minOutstandingMs == 0 (the default), every outstanding
     * block is eligible, including those whose request time is unknown.
     * With a positive threshold, only blocks with a known age at or above
     * the threshold are eligible.
     */
    public static boolean outstandingLongEnough(long outstandingMs, long minOutstandingMs) {
        if (minOutstandingMs <= 0) return true;
        return outstandingMs >= minOutstandingMs;
    }

    public static boolean[] outstandingFlags(com.biglybt.core.peer.impl.PEPeerControl control,
            com.biglybt.core.disk.DiskManager disk, com.biglybt.core.peer.PEPiece piece) {
        if (piece == null || piece.getNbBlocks() == 0) return new boolean[0];
        boolean[] flags = new boolean[piece.getNbBlocks()];
        java.util.List<com.biglybt.core.peer.PEPeer> peers = null;
        for (int b = 0; b < flags.length; b++) {
            if (piece.isDownloaded(b) || piece.isWritten(b)) continue;
            if (piece.isRequested(b)) {
                flags[b] = true;
                continue;
            }
            if (control == null || disk == null) continue;
            if (peers == null) peers = control.getPeers();
            if (peers == null) continue;
            com.biglybt.core.disk.DiskManagerReadRequest request = disk.createReadRequest(
                piece.getPieceNumber(), b * com.biglybt.core.disk.DiskManager.BLOCK_SIZE, piece.getBlockSize(b));
            for (com.biglybt.core.peer.PEPeer peer : peers) {
                if (peer instanceof com.biglybt.core.peer.impl.PEPeerTransport
                    && ((com.biglybt.core.peer.impl.PEPeerTransport)peer).getRequestIndex(request) >= 0) {
                    flags[b] = true;
                    break;
                }
            }
        }
        return flags;
    }

    /** Backward-compatible wrapper: 2 s cadence (existing default). */
    public boolean due(int piece, long now, boolean covered) {
        return due(piece, now, covered, DEFAULT_INTERVAL_MS);
    }

    public boolean due(int piece, long now, boolean covered, long intervalMs) {
        if (piece != lastPiece) { lastPiece = piece; lastRequest = Long.MIN_VALUE; }
        if (piece < 0 || !covered) return false;
        long interval = intervalMs < 0 ? 0 : intervalMs;
        if (lastRequest != Long.MIN_VALUE && now-lastRequest < interval) return false;
        lastRequest = now;
        return true;
    }

    /**
     * Fire when only the last missing block(s) have been outstanding at least
     * {@code thresholdMs}, throttled to once per threshold on the same piece.
     */
    public boolean lastBlockDue(int piece, long now, boolean lastBlockCase, long oldestOutstandingMs, long thresholdMs) {
        if (piece != lastBlockPiece) { lastBlockPiece = piece; lastBlockFire = Long.MIN_VALUE; }
        if (piece < 0 || !lastBlockCase) return false;
        long threshold = Math.max(0L, thresholdMs);
        if (oldestOutstandingMs < 0 || oldestOutstandingMs < threshold) return false;
        if (lastBlockFire != Long.MIN_VALUE && now - lastBlockFire < Math.max(1L, threshold)) return false;
        lastBlockFire = now;
        return true;
    }

    public static boolean isRerequestEnabled() {
        try {
            return DownloadControlBT.isProfileEnabled()
                && com.biglybt.core.config.COConfigurationManager.getBooleanParameter(CFG_ENABLED, DEFAULT_ENABLED);
        } catch (Throwable t) {
            return DownloadControlBT.isProfileEnabled() && DEFAULT_ENABLED;
        }
    }

    public static int rerequestIntervalMs() {
        try {
            int s = com.biglybt.core.config.COConfigurationManager.getIntParameter(CFG_SECONDS, DEFAULT_SECONDS);
            return Math.max(0, s) * 1000;
        } catch (Throwable t) {
            return DEFAULT_INTERVAL_MS;
        }
    }

    public static long minOutstandingMs() {
        try {
            int s = com.biglybt.core.config.COConfigurationManager.getIntParameter(
                CFG_MIN_OUTSTANDING_SECONDS, DEFAULT_MIN_OUTSTANDING_SECONDS);
            return Math.max(0, s) * 1000L;
        } catch (Throwable t) {
            return DEFAULT_MIN_OUTSTANDING_SECONDS * 1000L;
        }
    }

    public static boolean isLastBlockEnabled() {
        try {
            return DownloadControlBT.isProfileEnabled()
                && com.biglybt.core.config.COConfigurationManager.getBooleanParameter(
                    CFG_LAST_BLOCK_ENABLED, DEFAULT_LAST_BLOCK_ENABLED);
        } catch (Throwable t) {
            return DownloadControlBT.isProfileEnabled() && DEFAULT_LAST_BLOCK_ENABLED;
        }
    }

    public static long lastBlockThresholdMs() {
        try {
            int s = com.biglybt.core.config.COConfigurationManager.getIntParameter(
                CFG_LAST_BLOCK_SECONDS, DEFAULT_LAST_BLOCK_SECONDS);
            return Math.max(0, s) * 1000L;
        } catch (Throwable t) {
            return DEFAULT_LAST_BLOCK_SECONDS * 1000L;
        }
    }
}
