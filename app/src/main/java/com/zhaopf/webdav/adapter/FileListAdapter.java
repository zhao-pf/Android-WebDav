package com.zhaopf.webdav.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.zhaopf.webdav.R;
import com.zhaopf.webdav.model.WebDavFile;
import com.zhaopf.webdav.util.FileHelper;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class FileListAdapter extends RecyclerView.Adapter<FileListAdapter.ViewHolder> {

    private final List<WebDavFile> files = new ArrayList<>();
    private final OnFileItemClickListener clickListener;

    public FileListAdapter(OnFileItemClickListener listener) {
        this.clickListener = listener;
    }

    public void setFiles(List<WebDavFile> newFiles) {
        files.clear();
        files.addAll(newFiles);
        Collections.sort(files, (a, b) -> {
            if (a.isDirectory() && !b.isDirectory()) return -1;
            if (!a.isDirectory() && b.isDirectory()) return 1;
            return a.getName().compareToIgnoreCase(b.getName());
        });
        notifyDataSetChanged();
    }

    public WebDavFile getItem(int position) {
        return files.get(position);
    }

    @Override
    public int getItemCount() {
        return files.size();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_file, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        WebDavFile file = files.get(position);
        holder.name.setText(file.getName());

        if (file.isDirectory()) {
            holder.icon.setImageResource(R.drawable.ic_folder);
            holder.details.setText("");
        } else {
            holder.icon.setImageResource(R.drawable.ic_file);
            holder.details.setText(
                    FileHelper.formatSize(file.getSize()) + "  " +
                            FileHelper.formatDate(file.getLastModified())
            );
        }

        holder.itemView.setOnClickListener(v -> clickListener.onFileClick(file));
        holder.itemView.setOnLongClickListener(v -> {
            clickListener.onFileLongClick(file);
            return true;
        });
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        final ImageView icon;
        final TextView name;
        final TextView details;

        ViewHolder(View itemView) {
            super(itemView);
            icon = itemView.findViewById(R.id.iv_icon);
            name = itemView.findViewById(R.id.tv_file_name);
            details = itemView.findViewById(R.id.tv_file_details);
        }
    }
}
