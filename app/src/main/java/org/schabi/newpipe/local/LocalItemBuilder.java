package org.schabi.newpipe.local;

import android.content.Context;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import org.schabi.newpipe.database.LocalItem;
import org.schabi.newpipe.database.playlist.model.PlaylistRemoteEntity;
import org.schabi.newpipe.util.OnClickGesture;

/*
 * Created by Christian Schabesberger on 26.09.16.
 * <p>
 * Copyright (C) Christian Schabesberger 2016 <chris.schabesberger@mailbox.org>
 * InfoItemBuilder.java is part of NewPipe.
 * <p>
 * NewPipe is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 * <p>
 * NewPipe is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 * <p>
 * You should have received a copy of the GNU General Public License
 * along with NewPipe.  If not, see <http://www.gnu.org/licenses/>.
 */

public class LocalItemBuilder {

    /**
     * Called when the thumbnail of a remote playlist could not be loaded, so that the stored
     * metadata can be refreshed and a working thumbnail URL fetched.
     */
    public interface OnThumbnailErrorListener {
        void onThumbnailError(@NonNull PlaylistRemoteEntity playlist);
    }

    private final Context context;

    private OnClickGesture<LocalItem> onSelectedListener;
    private OnThumbnailErrorListener onThumbnailErrorListener;

    public LocalItemBuilder(final Context context) {
        this.context = context;
    }

    public Context getContext() {
        return context;
    }

    public OnClickGesture<LocalItem> getOnItemSelectedListener() {
        return onSelectedListener;
    }

    public void setOnItemSelectedListener(final OnClickGesture<LocalItem> listener) {
        this.onSelectedListener = listener;
    }

    @Nullable
    public OnThumbnailErrorListener getOnThumbnailErrorListener() {
        return onThumbnailErrorListener;
    }

    public void setOnThumbnailErrorListener(
            @Nullable final OnThumbnailErrorListener listener) {
        this.onThumbnailErrorListener = listener;
    }
}
