package com.trdo.videoshort;

import android.content.Intent;
import android.media.MediaPlayer;
import android.net.Uri;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.VideoView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.firebase.ui.database.FirebaseRecyclerAdapter;
import com.firebase.ui.database.FirebaseRecyclerOptions;

public class VideosFireBaseAdapter extends FirebaseRecyclerAdapter<Video1Model, VideosFireBaseAdapter.MyHolder>{
    private boolean isFav = false;

    public VideosFireBaseAdapter(@NonNull FirebaseRecyclerOptions<Video1Model> options) {
        super(options);
    }

    @NonNull
    @Override
    public MyHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.single_video_row, parent, false);
        return new MyHolder(view);
    }

    @Override
    protected void onBindViewHolder(@NonNull MyHolder holder, int position, @NonNull Video1Model model) {
        holder.textVideoTitle.setText(model.getTitle());
        holder.textVideoDescription.setText(model.getDesc());

        // Gán đường dẫn video và bắt đầu stream
        holder.videoView.setVideoURI (Uri.parse(model.getUrl()));

        // Xử lý khi video phát xong (phát lại)
        holder.videoView.setOnCompletionListener(new MediaPlayer.OnCompletionListener() {
            @Override
            public void onCompletion (MediaPlayer mp) {
                mp.start();
            }
        });

        // Xử lý khi video đã chuẩn bị xong
        holder.videoView.setOnPreparedListener(new MediaPlayer.OnPreparedListener() {
            @Override
            public void onPrepared (MediaPlayer mp) {
                holder.videoProgressBar.setVisibility(View.GONE);
                mp.start();

                // Logic chỉnh tỷ lệ video để vừa màn hình
                float videoRatio = mp.getVideoWidth() / (float) mp.getVideoHeight();
                float screenRatio = holder.videoView.getWidth() / (float) holder.videoView.getHeight();
                float scale = videoRatio / screenRatio;

                if(scale >= 1f) {
                    holder.videoView.setScaleX(scale);
                } else {
                    holder.videoView.setScaleY(1f/scale);
                }
            }
        });




        holder.imTopUser.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                 try {
                    Class<?> profileClass = Class.forName("com.trdo.videoshort.ProfileActivity");
                    Intent intent = new Intent(v.getContext(), profileClass);
                    v.getContext().startActivity(intent);
                } catch (ClassNotFoundException e) {
                    android.util.Log.e("VideosFireBaseAdapter", "ProfileActivity not found. Please create it.");
                }
            }
        });
    }

    public class MyHolder extends RecyclerView.ViewHolder{
        VideoView videoView;
        ProgressBar videoProgressBar;
        TextView textVideoTitle;
        TextView textVideoDescription;
        TextView textLikeCount;     
        TextView textDislikeCount;  
        ImageView imPerson;  // avatar người đăng
        ImageView imTopUser; // avatar người đăng
        ImageView favorites;
        ImageView imDislike;
        ImageView imShare;
        ImageView imMore;

        public MyHolder(@NonNull View itemView) {
            super(itemView);
            
            videoView = itemView.findViewById(R.id.videoView);
            videoProgressBar = itemView.findViewById(R.id.videoProgressBar);
            
            // Text View Title và Desc
            textVideoTitle = itemView.findViewById(R.id.textVideoTitle);
            textVideoDescription = itemView.findViewById(R.id.textVideoDescription);
            
            imPerson = itemView.findViewById(R.id.imPerson);
            imTopUser = itemView.findViewById(R.id.imTopUser);
            
            favorites = itemView.findViewById(R.id.favorites);
            imDislike = itemView.findViewById(R.id.imDislike);
            imShare = itemView.findViewById(R.id.imShare);
            imMore = itemView.findViewById(R.id.imMore);
            
            textLikeCount = itemView.findViewById(R.id.textLikeCount); 
            textDislikeCount = itemView.findViewById(R.id.textDislikeCount);
        }
    }
}
