package com.scube.msl;
/**
 * SelectImageClickListener Interface is called when new image is clicked
 */
public interface SelectImageClickListener {
    void onSelectNewImageClicked();

    void onDeleteSelectedImageClicked(int position);

    void AlertDialogShow(int position);
//    void onZoomSelectedImageClicked(int position);
}
