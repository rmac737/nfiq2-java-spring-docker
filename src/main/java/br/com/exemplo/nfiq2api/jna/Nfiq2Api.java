package br.com.exemplo.nfiq2api.jna;

import com.sun.jna.Library;
import com.sun.jna.Pointer;
import com.sun.jna.ptr.IntByReference;
import com.sun.jna.ptr.PointerByReference;

public interface Nfiq2Api extends Library {

    void GetNfiq2Version(IntByReference major, IntByReference minor, IntByReference patch, PointerByReference ocv);

    Pointer InitNfiq2(PointerByReference hash);

    int ComputeNfiq2Score(int fpos, byte[] pixels, int size, int width, int height, int ppi);
}
