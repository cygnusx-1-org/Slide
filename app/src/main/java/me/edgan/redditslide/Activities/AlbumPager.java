package me.edgan.redditslide.Activities;

import static me.edgan.redditslide.Notifications.ImageDownloadNotificationService.EXTRA_SUBMISSION_TITLE;

import android.app.Activity;
import android.app.Dialog;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.graphics.Typeface;
import android.net.Uri;
import android.os.AsyncTask;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.widget.AdapterView;
import android.widget.GridView;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.widget.Toolbar;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentActivity;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentStatePagerAdapter;
import androidx.viewpager.widget.ViewPager;
import com.devspark.robototextview.RobotoTypefaces;
import com.nostra13.universalimageloader.core.DisplayImageOptions;
import com.nostra13.universalimageloader.core.assist.ImageScaleType;
import com.nostra13.universalimageloader.core.listener.SimpleImageLoadingListener;
import com.sothree.slidinguppanel.SlidingUpPanelLayout;
import java.util.ArrayList;
import java.util.List;
import me.edgan.redditslide.Adapters.ImageGridAdapter;
import me.edgan.redditslide.Fragments.BlankFragment;
import me.edgan.redditslide.Fragments.SubmissionsView;
import me.edgan.redditslide.ImgurAlbum.AlbumUtils;
import me.edgan.redditslide.ImgurAlbum.Image;
import me.edgan.redditslide.OpenRedditLink;
import me.edgan.redditslide.R;
import me.edgan.redditslide.Reddit;
import me.edgan.redditslide.SettingValues;
import me.edgan.redditslide.SpoilerRobotoTextView;
import me.edgan.redditslide.Views.ExoVideoView;
import me.edgan.redditslide.Views.ImageSource;
import me.edgan.redditslide.Views.SubsamplingScaleImageView;
import me.edgan.redditslide.Views.ToolbarColorizeHelper;
import me.edgan.redditslide.Visuals.ColorPreferences;
import me.edgan.redditslide.Visuals.FontPreferences;
import me.edgan.redditslide.util.DialogUtil;
import me.edgan.redditslide.util.GifUtils;
import me.edgan.redditslide.util.ImageSaveUtils;
import me.edgan.redditslide.util.LinkUtil;
import me.edgan.redditslide.util.LogUtil;
import me.edgan.redditslide.util.MiscUtil;
import me.edgan.redditslide.util.NetworkUtil;
import me.edgan.redditslide.util.StorageUtil;
import me.edgan.redditslide.util.SubmissionParser;
import org.jspecify.annotations.NullMarked;

/**
 * Created by ccrama on 1/25/2016.
 *
 * <p>This is an extension of Album.java which utilizes a ViewPager for Imgur content instead of a
 * RecyclerView (horizontal vs vertical). It also supports gifs and progress bars which Album.java
 * doesn't.
 */
@NullMarked
public class AlbumPager extends BaseSaveActivity {
    private static int adapterPosition;
    public static final String SUBREDDIT = "subreddit";

    @Nullable ViewPager p;
    @Nullable public List<Image> images;

    @Nullable private String lastContentUrl;
    private int lastIndex = -1;

    private static final String TAG = "AlbumPager";

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int id = item.getItemId();

        if (id == android.R.id.home) {
            getOnBackPressedDispatcher().onBackPressed();
        }
        if (id == R.id.vertical) {
            SettingValues.albumSwipe = false;
            SettingValues.prefs.edit().putBoolean(SettingValues.PREF_ALBUM_SWIPE, false).apply();
            Intent i = new Intent(AlbumPager.this, Album.class);
            if (getIntent().hasExtra(MediaView.SUBMISSION_URL)) {
                i.putExtra(
                        MediaView.SUBMISSION_URL,
                        getIntent().getStringExtra(MediaView.SUBMISSION_URL));
            }
            if (getIntent().hasExtra(SUBREDDIT)) {
                i.putExtra(SUBREDDIT, getIntent().getStringExtra(SUBREDDIT));
            }
            if (getIntent().hasExtra(EXTRA_SUBMISSION_TITLE)) {
                i.putExtra(
                        EXTRA_SUBMISSION_TITLE, getIntent().getStringExtra(EXTRA_SUBMISSION_TITLE));
            }
            i.putExtras(getIntent());
            startActivity(i);
            finish();
        }

        if (id == R.id.grid) {
            requireToolbar().requireViewById(R.id.grid).callOnClick();
        }

        if (id == R.id.external) {
            LinkUtil.openExternally(MiscUtil.orEmpty(getIntent().getStringExtra("url")));
        }

        if (id == R.id.comments) {
            int adapterPosition = getIntent().getIntExtra(MediaView.ADAPTER_POSITION, -1);
            String submissionPermalink = getIntent().getStringExtra(MediaView.SUBMISSION_URL);
            boolean openCommentsDirect =
                    getIntent().getBooleanExtra(MediaView.EXTRA_OPEN_COMMENTS_DIRECT, false);
            if (openCommentsDirect && submissionPermalink != null) {
                OpenRedditLink.openUrl(this, "https://reddit.com" + submissionPermalink, false);
                finish();
            } else {
                finish();
                SubmissionsView.datachanged(adapterPosition);
            }
        }

        if (id == R.id.download && images != null) {
            int index = 0;
            for (final Image elem : images) {
                doImageSave(false, elem.getImageUrl(), index);
                index++;
            }
        }

        return super.onOptionsItemSelected(item);
    }

    public String subreddit = "";

    @Override public void onCreate(@Nullable Bundle savedInstanceState) {
        overrideSwipeFromAnywhere();
        super.onCreate(savedInstanceState);
        getTheme()
                .applyStyle(
                        new ColorPreferences(this)
                                .getDarkThemeSubreddit(ColorPreferences.FONT_STYLE),
                        true);
        MiscUtil.applyWideColorGamut(this);
        setContentView(R.layout.album_pager);

        // Keep the screen on
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);

        if (getIntent().hasExtra(SUBREDDIT)) {
            this.subreddit = MiscUtil.orEmpty(getIntent().getStringExtra(SUBREDDIT));
        }

        if (getIntent().hasExtra(EXTRA_SUBMISSION_TITLE)) {
            this.submissionTitle = MiscUtil.orEmpty(getIntent().getStringExtra(EXTRA_SUBMISSION_TITLE));
        }

        mToolbar = (Toolbar) requireViewById(R.id.toolbar);
        mToolbar.setTitle(R.string.type_album);
        ToolbarColorizeHelper.colorizeToolbar(mToolbar, Color.WHITE, this);
        setSupportActionBar(mToolbar);
        if (getSupportActionBar() != null) {
            java.util.Objects.requireNonNull(getSupportActionBar()).setDisplayHomeAsUpEnabled(true);
        }

        mToolbar.setPopupTheme(
                new ColorPreferences(this).getDarkThemeSubreddit(ColorPreferences.FONT_STYLE));

        adapterPosition = getIntent().getIntExtra(MediaView.ADAPTER_POSITION, -1);

        String url = MiscUtil.orEmpty(getIntent().getStringExtra("url"));
        pagerLoad = new LoadIntoPager(url, this);
        pagerLoad.executeOnExecutor(AsyncTask.THREAD_POOL_EXECUTOR);
    }

    LoadIntoPager pagerLoad;

    public class LoadIntoPager extends AlbumUtils.GetAlbumWithCallback {

        String url;

        public LoadIntoPager(@NonNull String url, @NonNull Activity baseActivity) {
            super(url, baseActivity);
            this.url = url;
        }

        @Override
        public void onError() {
            runOnUiThread(
                    new Runnable() {
                        @Override
                        public void run() {
                            // Imgur no longer has the album; show Reddit's copy of its cover.
                            if (Album.openPreviewFallback(AlbumPager.this)) {
                                finish();
                                return;
                            }
                            try {
                                DialogUtil.showWithCardBackground(new AlertDialog.Builder(AlbumPager.this)
                                        .setTitle(R.string.error_album_not_found)
                                        .setMessage(R.string.error_album_not_found_text)
                                        .setNegativeButton(
                                                R.string.btn_no, (dialog, which) -> finish())
                                        .setCancelable(false)
                                        .setPositiveButton(
                                                R.string.btn_yes,
                                                (dialog, which) -> {
                                                    Intent i =
                                                            new Intent(
                                                                    AlbumPager.this, Website.class);
                                                    i.putExtra(LinkUtil.EXTRA_URL, url);
                                                    startActivity(i);
                                                    finish();
                                                })
                                        );
                            } catch (Exception e) {
                                // Dialog on a host that finished while the album loaded.
                            }
                        }
                    });
        }

        @Override
        public boolean doWithData(final @Nullable List<Image> jsonElements) {
            // Nothing usable came back, so there are no pages to build; super has already told
            // onError(), which offers the link in a web view instead.
            if (!super.doWithData(jsonElements)) {
                return false;
            }

            // Use runOnUiThread to ensure the following UI code runs on the main thread
            runOnUiThread(
                    new Runnable() {
                        @Override
                        public void run() {
                            requireViewById(R.id.progress).setVisibility(View.GONE);
                            images = new ArrayList<>(jsonElements);
                            // Captured for the nested callbacks below: they run later, so NullAway
                            // cannot prove the fields are still set by then, and a local can.
                            final List<Image> loadedImages = images;

                            p = (ViewPager) findViewById(R.id.images_horizontal);
                            final ViewPager loadedPager = p;
                            // Keep two pages loaded on each side (matches RedditGalleryPager) so that
                            // at image X the viewer has already warmed X+1 and X+2 — each offscreen
                            // page's fragment downloads its image eagerly in onCreateView. ViewPager
                            // only instantiates pages in range [0, count), so near the end (X+2 or even
                            // X+1 past the last image) it simply loads fewer pages; the "X+2 doesn't
                            // exist" case needs no explicit guard.
                            loadedPager.setOffscreenPageLimit(2);

                            if (getSupportActionBar() != null) {
                                java.util.Objects.requireNonNull(getSupportActionBar()).setSubtitle(1 + "/" + loadedImages.size());
                            }

                            AlbumViewPagerAdapter adapter =
                                    new AlbumViewPagerAdapter(getSupportFragmentManager());
                            loadedPager.setAdapter(adapter);

                            int startPage = 0;

                            if (SettingValues.oldSwipeMode) {
                                startPage = 1;
                                // Set an opaque background for the ViewPager
                                MiscUtil.setupOldSwipeModeBackground(AlbumPager.this, p);
                            }

                            loadedPager.setCurrentItem(startPage);

                            // Reset the currently playing position
                            Gif.currentlyPlayingPosition = -1;

                            requireViewById(R.id.grid)
                                    .setOnClickListener(
                                            new View.OnClickListener() {
                                                @Override
                                                public void onClick(View v) {
                                                    LayoutInflater l = getLayoutInflater();
                                                    View body =
                                                            l.inflate(
                                                                    R.layout.album_grid_dialog,
                                                                    null,
                                                                    false);
                                                    GridView gridview =
                                                            body.requireViewById(R.id.images);
                                                    gridview.setAdapter(
                                                            new ImageGridAdapter(
                                                                    AlbumPager.this, loadedImages));

                                                    final AlertDialog.Builder b =
                                                            new AlertDialog.Builder(AlbumPager.this)
                                                                    .setView(body);
                                                    final Dialog d = b.create();
                                                    gridview.setOnItemClickListener(
                                                            new AdapterView.OnItemClickListener() {
                                                                @Override public void onItemClick(
                                                                        AdapterView<?> parent,
                                                                        View v,
                                                                        int position,
                                                                        long id) {
                                                                    loadedPager.setCurrentItem(position + 1);
                                                                    d.dismiss();
                                                                }
                                                            });
                                                    DialogUtil.matchDialogToCardBackground(d);
                                                    d.show();
                                                }
                                            });

                            p.addOnPageChangeListener(
                                    new ViewPager.SimpleOnPageChangeListener() {
                                        @Override
                                        public void onPageScrolled(
                                                int position,
                                                float positionOffset,
                                                int positionOffsetPixels) {
                                            if (SettingValues.oldSwipeMode) {
                                                if (position != 0) {
                                                    if (getSupportActionBar() != null) {
                                                        java.util.Objects.requireNonNull(getSupportActionBar())
                                                                .setSubtitle(
                                                                        (position)
                                                                                + "/"
                                                                                + loadedImages.size());
                                                    }
                                                }
                                                if (position == 0 && positionOffset < 0.2) {
                                                    finish();
                                                }
                                            } else {
                                                if (getSupportActionBar() != null) {
                                                    java.util.Objects.requireNonNull(getSupportActionBar())
                                                            .setSubtitle(
                                                                    (position + 1)
                                                                            + "/"
                                                                            + loadedImages.size());
                                                }
                                            }
                                        }

                                        @Override
                                        public void onPageSelected(int position) {
                                            if (adapter != null && adapter.getCount() > 0) {
                                                int adjustedPosition = position;
                                                if (SettingValues.oldSwipeMode && position > 0) {
                                                    adjustedPosition = position - 1;
                                                }
                                                FragmentManager fm = getSupportFragmentManager();
                                                for (int i = 0; i < adapter.getCount(); i++) {
                                                    String tag = "android:switcher:" + R.id.images_horizontal + ":" + i;
                                                    Fragment frag = fm.findFragmentByTag(tag);
                                                    if (frag instanceof Gif) {
                                                        ((Gif)frag).setPlaybackActive(i == adjustedPosition);
                                                    }
                                                }
                                            }
                                        }
                                    });

                            adapter.notifyDataSetChanged();
                        }
                    });
            return true;
        }
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        MenuInflater inflater = getMenuInflater();
        inflater.inflate(R.menu.album_pager, menu);
        adapterPosition = getIntent().getIntExtra(MediaView.ADAPTER_POSITION, -1);
        if (adapterPosition < 0) {
            menu.findItem(R.id.comments).setVisible(false);
        }
        return true;
    }

    private class AlbumViewPagerAdapter extends FragmentStatePagerAdapter {
        AlbumViewPagerAdapter(FragmentManager m) {
            super(m, BEHAVIOR_RESUME_ONLY_CURRENT_FRAGMENT);
        }

        @NonNull
        @Override
        public Fragment getItem(int i) {
            if (SettingValues.oldSwipeMode) {
                if (i == 0) {
                    return new BlankFragment();
                }
                i--;
            }
            if (images == null) {
                // The album never loaded; getCount answers 0 on that path, so this is unreachable
                // in practice and BlankFragment is what the oldSwipeMode branch above already uses.
                return new BlankFragment();
            }
            Image current = images.get(i);
            Fragment f;
            if (current.animated()) {
                f = new Gif();
            } else {
                f = new ImageFullNoSubmission();
            }
            Bundle args = new Bundle();
            args.putInt("page", i);
            f.setArguments(args);
            return f;
        }

        @Override
        public int getCount() {
            if (images == null) {
                return 0;
            }
            if (SettingValues.oldSwipeMode) {
                return images.size() + 1;
            } else {
                return images.size();
            }
        }
    }

    public static class Gif extends Fragment {
        private int i = 0;
        private View gif;
        ViewGroup rootView;
        ProgressBar loader;

        // Static tracking of which fragment is currently playing
        // Use package-private for access from AlbumPager
        static int currentlyPlayingPosition = -1;

        public void setPlaybackActive(boolean active) {
            if (gif != null && gif instanceof ExoVideoView) {
                if (active) {
                    ((ExoVideoView) gif).play();
                    gif.setVisibility(View.VISIBLE);
                } else {
                    ((ExoVideoView) gif).stop(); // Stop and release resources
                    gif.setVisibility(View.GONE);
                }
            }
        }

        @Override
        public void setUserVisibleHint(boolean isVisibleToUser) {
            super.setUserVisibleHint(isVisibleToUser);
            // No-op: playback is now controlled by onPageSelected
        }

        private int getCurrentPagerPosition() {
            Activity activity = getActivity();
            if (activity instanceof AlbumPager) {
                ViewPager pager = activity.findViewById(R.id.images_horizontal);
                if (pager != null) {
                    int pos = pager.getCurrentItem();
                    if (SettingValues.oldSwipeMode && pos > 0) {
                        return pos - 1;
                    } else {
                        return pos;
                    }
                }
            }
            return -1;
        }

        @Override
        public View onCreateView(
            LayoutInflater inflater,
            @Nullable ViewGroup container,
            @Nullable Bundle savedInstanceState) {
            rootView =
                    (ViewGroup)
                            inflater.inflate(R.layout.submission_gifcard_album, container, false);
            loader = rootView.requireViewById(R.id.gifprogress);

            gif = rootView.findViewById(R.id.gif);

            // Set root view to fully opaque to prevent transparency issues
            rootView.setAlpha(1.0f);
            rootView.setBackgroundColor(Color.BLACK);

            gif.setVisibility(View.VISIBLE);

            final ExoVideoView v = (ExoVideoView) gif;
            v.clearFocus();

            // Find and hide the play button in the layout
            ImageView playButton = rootView.findViewById(R.id.playbutton);
            if (playButton != null) {
                playButton.setVisibility(View.GONE);
            }

            // Attach mute button and HQ button if they exist in the layout
            ImageView muteButton = rootView.findViewById(R.id.mute);
            if (muteButton != null) {
                v.attachMuteButton(muteButton);
            }

            ImageView hqButton = rootView.findViewById(R.id.hq);
            if (hqButton != null) {
                v.attachHqButton(hqButton);
            }

            ImageView speedButton = rootView.findViewById(R.id.speed);
            if (speedButton != null) {
                final List<Image> albumImages = ((AlbumPager) requireActivity()).images;
                if (albumImages != null && albumImages.get(i).animated()) {
                    speedButton.setVisibility(View.VISIBLE);
                    v.attachSpeedButton(speedButton, requireActivity());
                } else {
                    speedButton.setVisibility(View.GONE);
                }
            }

            // Set up rotation buttons for videos
            ImageView rotateButton = rootView.findViewById(R.id.rotate_right);
            ImageView rotateLeftButton = rootView.findViewById(R.id.rotate_left);

            if (rotateButton != null && rotateLeftButton != null) {
                // Show rotation buttons for videos
                rotateButton.setVisibility(View.VISIBLE);
                rotateLeftButton.setVisibility(View.VISIBLE);

                rotateButton.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {
                        if (v != null) {
                            v.rotateRight();
                        }
                    }
                });

                rotateLeftButton.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {
                        if (v != null) {
                            v.rotateLeft();
                        }
                    }
                });
            }

            // Guarded rather than defaulted: an empty url is not a harmless "nothing to show".
            // AsyncLoadGif builds its Request outside its try block, and okhttp's
            // Request.Builder.url("") throws IllegalArgumentException, so a default would swap one
            // crash for another. With no album there is nothing to play, so stop here.
            final List<Image> albumImages = ((AlbumPager) requireActivity()).images;
            if (albumImages == null) {
                loader.setVisibility(View.GONE);
                return rootView;
            }
            final String url = albumImages.get(i).getImageUrl();

            // Important: Always start with autostart=false
            // We'll control playback manually after load
            new GifUtils.AsyncLoadGif(
                            requireActivity(),
                            rootView.findViewById(R.id.gif),
                            loader,
                            false, // closeIfNull
                            false, // NEVER autostart
                            rootView.requireViewById(R.id.size),
                            ((AlbumPager) requireActivity()).subreddit,
                            requireActivity().getIntent().getStringExtra(EXTRA_SUBMISSION_TITLE))
                    .execute(url);

            rootView.findViewById(R.id.more)
                    .setOnClickListener(
                            new View.OnClickListener() {
                                @Override
                                public void onClick(View v) {
                                    // A detached fragment has no host here; there is nothing to act on.
                                    final FragmentActivity activity = getActivity();
                                    if (activity == null) {
                                        return;
                                    }
                                    ((AlbumPager) activity).showBottomSheetImage(url, true, i);
                                }
                            });
            rootView.findViewById(R.id.save)
                    .setOnClickListener(
                            new View.OnClickListener() {
                                @Override
                                public void onClick(View v) {
                                    if (url != null && getActivity() != null) {
                                        ((AlbumPager) getActivity()).doImageSave(true, url, i);
                                    } else if (url == null) {
                                        LogUtil.i("URL is null");
                                    } else if (getActivity() == null) {
                                        LogUtil.i("getActivity is null");
                                    }
                                }
                            });
            if (!SettingValues.imageDownloadButton) {
                rootView.findViewById(R.id.save).setVisibility(View.INVISIBLE);
            }

            // Add comment button logic
            View comments = rootView.findViewById(R.id.comments);
            if (comments != null) {
                if (requireActivity().getIntent().hasExtra(MediaView.SUBMISSION_URL)) {
                    final String submissionPermalink =
                            requireActivity()
                                    .getIntent()
                                    .getStringExtra(MediaView.SUBMISSION_URL);
                    final boolean openCommentsDirect =
                            requireActivity()
                                    .getIntent()
                                    .getBooleanExtra(
                                            MediaView.EXTRA_OPEN_COMMENTS_DIRECT, false);
                    comments.setOnClickListener(new View.OnClickListener() {
                        @Override
                        public void onClick(View v) {
                            // A detached fragment has no host here; there is nothing to act on.
                            final FragmentActivity activity = getActivity();
                            if (activity == null) {
                                return;
                            }
                            if (openCommentsDirect && submissionPermalink != null) {
                                OpenRedditLink.openUrl(
                                        activity,
                                        "https://reddit.com" + submissionPermalink,
                                        false);
                                activity.finish();
                            } else {
                                activity.finish();
                                SubmissionsView.datachanged(adapterPosition);
                            }
                        }
                    });
                } else {
                    comments.setVisibility(View.GONE);
                }
            }

            // Adjust button sizes for small screens
            MiscUtil.adjustButtonSizesForSmallScreens(rootView, requireActivity());

            return rootView;
        }

        @Override
        public void onCreate(@Nullable Bundle savedInstanceState) {
            super.onCreate(savedInstanceState);
            Bundle bundle = requireArguments();
            i = bundle.getInt("page", 0);
        }

        @Override
        public void onResume() {
            super.onResume();
            // Only play if this fragment is visible and is the current playing position
            if (getUserVisibleHint() && getCurrentPagerPosition() == i &&
                gif != null && gif instanceof ExoVideoView) {
                ((ExoVideoView) gif).play();
            }
        }

        @Override
        public void onPause() {
            super.onPause();
            if (gif != null && gif instanceof ExoVideoView) {
                ((ExoVideoView) gif).pause();
            }
        }

        @Override
        public void onDestroyView() {
            super.onDestroyView();
            if (gif != null && gif instanceof ExoVideoView) {
                ((ExoVideoView) gif).pause();
            }
        }
    }

    public void showBottomSheetImage(
            final String contentUrl, final boolean isGif, final int index) {
        LinkUtil.showImageLinkBottomSheet(
                this, contentUrl, isGif, () -> doImageSave(isGif, contentUrl, index));
    }

    @Override public void doImageSave(boolean isGif, String contentUrl, int index) {
        ImageSaveUtils.doImageSave(
                this,
                isGif,
                contentUrl,
                index,
                subreddit,
                submissionTitle,
                this::showFirstDialog
        );
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        // Handle directory selection
        if (requestCode == StorageUtil.REQUEST_STORAGE_ACCESS && resultCode == Activity.RESULT_OK) {
            if (data != null) {
                Uri selectedUri = data.getData();

                if (selectedUri != null) {
                    // Persist the selected URI
                    StorageUtil.saveStorageUri(this, selectedUri);

                    // Retry the last attempted save if applicable
                    if (lastContentUrl != null) {
                        doImageSave(false, lastContentUrl, lastIndex);
                        lastContentUrl = null; // Clear after retry
                    }
                } else {
                    Toast.makeText(this, R.string.error_directory_not_selected, Toast.LENGTH_SHORT)
                            .show();
                }
            }
        }
    }

    @Override
    protected void onStoragePermissionGranted() {
        // After getting SAF permission, retry the last attempted save if available
        if (lastContentUrl != null) {
            doImageSave(false, lastContentUrl, lastIndex);
            lastContentUrl = null; // Clear after retry
        }
    }

    public static class ImageFullNoSubmission extends Fragment {
        /** Whether this album holds exactly one image; false when the album never loaded. */
        private boolean isSingleImageAlbum() {
            // A detached fragment has no host here; there is nothing to act on.
            final FragmentActivity activity = getActivity();
            if (activity == null) {
                return false;
            }
            List<Image> albumImages = ((AlbumPager) activity).images;
            return albumImages != null && albumImages.size() == 1;
        }

        private int i = 0;
        private int currentRotation = 0; // Track current rotation in degrees (0, 90, 180, 270)

        public ImageFullNoSubmission() {}

        @Override
        public View onCreateView(
            LayoutInflater inflater,
            @Nullable ViewGroup container,
            @Nullable Bundle savedInstanceState) {
            final ViewGroup rootView =
                    (ViewGroup) inflater.inflate(R.layout.album_image_pager, container, false);

            if (((AlbumPager) requireActivity()).images == null) {
                ((AlbumPager) requireActivity()).pagerLoad.onError();
            } else {
                final Image current = ((AlbumPager) requireActivity()).images.get(i);
                final String url = current.getImageUrl();
                boolean lq = false;
                if (SettingValues.loadImageLq
                        && (SettingValues.lowResAlways
                                || (!NetworkUtil.isConnectedWifi(requireActivity())
                                        && SettingValues.lowResMobile))) {
                    String lqurl = MiscUtil.orEmpty(lowQualityUrl(url));
                    loadImage(
                            rootView, this, lqurl, ((AlbumPager) requireActivity()).images.size() == 1);
                    lq = true;
                } else {
                    loadImage(rootView, this, url, ((AlbumPager) requireActivity()).images.size() == 1);
                }

                View more = rootView.findViewById(R.id.more);
                if (more != null) {
                    more.setOnClickListener(
                            new View.OnClickListener() {
                                @Override
                                public void onClick(View v) {
                                    // A click can arrive after the page detaches.
                                    final FragmentActivity activity = getActivity();
                                    if (activity == null) {
                                        return;
                                    }
                                    ((AlbumPager) activity)
                                            .showBottomSheetImage(url, false, i);
                                }
                            });
                }
                View save = rootView.findViewById(R.id.save);
                if (save != null) {
                    save.setOnClickListener(
                            new View.OnClickListener() {
                                @Override
                                public void onClick(View v2) {
                                    // A click can arrive after the page detaches.
                                    final FragmentActivity activity = getActivity();
                                    if (activity == null) {
                                        return;
                                    }
                                    ((AlbumPager) activity)
                                            .doImageSave(false, url, i);
                                }
                            });
                    if (!SettingValues.imageDownloadButton) {
                        save.setVisibility(View.INVISIBLE);
                    }
                }
                View panel = rootView.findViewById(R.id.panel);
                if (panel != null) {
                    panel.setVisibility(View.GONE);
                }
                View margin = rootView.findViewById(R.id.margin);
                if (margin != null) {
                    margin.setPadding(0, 0, 0, 0);
                }
                View hq = rootView.findViewById(R.id.hq);
                if (hq != null) {
                    hq.setVisibility(View.GONE);
                }
                View comments = rootView.findViewById(R.id.comments);
                if (requireActivity().getIntent().hasExtra(MediaView.SUBMISSION_URL)) {
                    if (comments != null) {
                        final String submissionPermalink =
                                requireActivity()
                                        .getIntent()
                                        .getStringExtra(MediaView.SUBMISSION_URL);
                        final boolean openCommentsDirect =
                                requireActivity()
                                        .getIntent()
                                        .getBooleanExtra(
                                                MediaView.EXTRA_OPEN_COMMENTS_DIRECT, false);
                        comments.setOnClickListener(
                                new View.OnClickListener() {
                                    @Override
                                    public void onClick(View v) {
                                        // A detached fragment has no host here; there is nothing to act on.
                                        final FragmentActivity activity = getActivity();
                                        if (activity == null) {
                                            return;
                                        }
                                        if (openCommentsDirect && submissionPermalink != null) {
                                            OpenRedditLink.openUrl(
                                                    activity,
                                                    "https://reddit.com" + submissionPermalink,
                                                    false);
                                            activity.finish();
                                        } else {
                                            activity.finish();
                                            SubmissionsView.datachanged(adapterPosition);
                                        }
                                    }
                                });
                    }
                } else {
                    if (comments != null) {
                        comments.setVisibility(View.GONE);
                    }
                }
                {
                    String title = "";
                    String description = "";
                    if (current.getTitle() != null) {
                        List<String> text = SubmissionParser.getBlocks(current.getTitle());
                        title = text.get(0).trim();
                    }

                    if (current.getDescription() != null) {
                        List<String> text = SubmissionParser.getBlocks(current.getDescription());
                        description = text.get(0).trim();
                    }
                    if (title.isEmpty() && description.isEmpty()) {
                        rootView.findViewById(R.id.panel).setVisibility(View.GONE);
                        (rootView.findViewById(R.id.margin)).setPadding(0, 0, 0, 0);
                    } else if (title.isEmpty()) {
                        LinkUtil.setTextWithLinks(description, rootView.requireViewById(R.id.title));
                    } else {
                        LinkUtil.setTextWithLinks(title, rootView.requireViewById(R.id.title));
                        LinkUtil.setTextWithLinks(description, rootView.requireViewById(R.id.body));
                    }
                    {
                        int type =
                                new FontPreferences(requireContext())
                                        .getFontTypeComment()
                                        .getTypeface();
                        Typeface typeface;
                        if (type >= 0) {
                            typeface = RobotoTypefaces.obtainTypeface(requireContext(), type);
                        } else {
                            typeface = Typeface.DEFAULT;
                        }
                        ((SpoilerRobotoTextView) rootView.requireViewById(R.id.body))
                                .setTypeface(typeface);
                    }
                    {
                        int type =
                                new FontPreferences(requireContext()).getFontTypeTitle().getTypeface();
                        Typeface typeface;
                        if (type >= 0) {
                            typeface = RobotoTypefaces.obtainTypeface(requireContext(), type);
                        } else {
                            typeface = Typeface.DEFAULT;
                        }
                        ((SpoilerRobotoTextView) rootView.requireViewById(R.id.title))
                                .setTypeface(typeface);
                    }
                    final SlidingUpPanelLayout l = rootView.requireViewById(R.id.sliding_layout);
                    rootView.requireViewById(R.id.title)
                            .setOnClickListener(
                                    new View.OnClickListener() {
                                        @Override
                                        public void onClick(View v) {
                                            l.setPanelState(
                                                    SlidingUpPanelLayout.PanelState.EXPANDED);
                                        }
                                    });
                    rootView.requireViewById(R.id.body)
                            .setOnClickListener(
                                    new View.OnClickListener() {
                                        @Override
                                        public void onClick(View v) {
                                            l.setPanelState(
                                                    SlidingUpPanelLayout.PanelState.EXPANDED);
                                        }
                                    });
                }
                View mute = rootView.findViewById(R.id.mute);
                if (mute != null) {
                    mute.setVisibility(View.GONE);
                }

                // Set up rotation buttons
                View rotateLeft = rootView.findViewById(R.id.rotate_left);
                View rotateRight = rootView.findViewById(R.id.rotate_right);

                if (rotateLeft != null) {
                    rotateLeft.setOnClickListener(new View.OnClickListener() {
                        @Override
                        public void onClick(View v) {
                            rotateImageLeft(rootView);
                        }
                    });
                }

                if (rotateRight != null) {
                    rotateRight.setOnClickListener(new View.OnClickListener() {
                        @Override
                        public void onClick(View v) {
                            rotateImageRight(rootView);
                        }
                    });
                }

                if (lq) {
                    rootView.findViewById(R.id.hq)
                            .setOnClickListener(
                                    new View.OnClickListener() {
                                        @Override
                                        public void onClick(View v) {
                                            loadImage(
                                                    rootView,
                                                    ImageFullNoSubmission.this,
                                                    url,
                                                    isSingleImageAlbum());
                                            rootView.findViewById(R.id.hq).setVisibility(View.GONE);
                                        }
                                    });
                } else {
                    rootView.findViewById(R.id.hq).setVisibility(View.GONE);
                }
            }

            if (currentRotation != 0) {
                SubsamplingScaleImageView imageView = rootView.findViewById(R.id.image);
                if (imageView != null) {
                    imageView.setOrientation(currentRotation);
                }
            }

            // Adjust button sizes for small screens
            MiscUtil.adjustButtonSizesForSmallScreens(rootView, requireActivity());

            return rootView;
        }

        @Override
        public void onCreate(@Nullable Bundle savedInstanceState) {
            super.onCreate(savedInstanceState);
            Bundle bundle = requireArguments();
            i = bundle.getInt("page", 0);
            if (savedInstanceState != null) {
                currentRotation = savedInstanceState.getInt("currentRotation", 0);
            }
        }

        @Override
        public void onSaveInstanceState(@NonNull Bundle outState) {
            super.onSaveInstanceState(outState);
            outState.putInt("currentRotation", currentRotation);
        }

        private void rotateImageLeft(View rootView) {
            currentRotation = (currentRotation - 90 + 360) % 360;
            refreshImageWithRotation(rootView);
        }

        private void rotateImageRight(View rootView) {
            currentRotation = (currentRotation + 90) % 360;
            refreshImageWithRotation(rootView);
        }

        private void refreshImageWithRotation(View rootView) {
            final SubsamplingScaleImageView imageView = rootView.findViewById(R.id.image);
            if (imageView != null) {
                // Set background to black to prevent ghosting
                imageView.setBackgroundColor(android.graphics.Color.BLACK);

                // Recycle the current image to clear any cached state
                imageView.recycle();

                // Apply the rotation and reload the image
                imageView.post(new Runnable() {
                    @Override
                    public void run() {
                        if (!isAdded()) return;
                        AlbumPager activity = (AlbumPager) getActivity();
                        if (activity == null || activity.images == null) return;

                        imageView.setOrientation(currentRotation);

                        // Reload the image
                        final Image current = activity.images.get(i);
                        final String url = current.getImageUrl();

                        if (SettingValues.loadImageLq
                                && (SettingValues.lowResAlways
                                        || (!NetworkUtil.isConnectedWifi(activity)
                                                && SettingValues.lowResMobile))) {
                            String lqurl = MiscUtil.orEmpty(lowQualityUrl(url));
                            loadImage(rootView, ImageFullNoSubmission.this, lqurl, activity.images.size() == 1);
                        } else {
                            loadImage(rootView, ImageFullNoSubmission.this, url, activity.images.size() == 1);
                        }
                    }
                });
            }
        }
    }

    public static void loadImage(final View rootView, Fragment f, String url, boolean single) {
        final SubsamplingScaleImageView image = rootView.findViewById(R.id.image);

        image.setMinimumDpi(70);
        image.setMinimumTileDpi(240);
        final TextView size = rootView.requireViewById(R.id.size);
        // A detached page has no Application to reach the image loader through, so nothing will
        // load; stop waiting rather than leave the spinner running, matching TumblrPager.
        final FragmentActivity activity = f.getActivity();
        if (activity == null) {
            size.setVisibility(View.GONE);
            rootView.requireViewById(R.id.progress).setVisibility(View.GONE);
            return;
        }
        ImageView fakeImage = new ImageView(activity);
        fakeImage.setLayoutParams(new LinearLayout.LayoutParams(image.getWidth(), image.getHeight()));
        fakeImage.setScaleType(ImageView.ScaleType.CENTER_CROP);

        DisplayImageOptions options = new DisplayImageOptions.Builder()
                .resetViewBeforeLoading(true)
                .cacheOnDisk(true)
                .imageScaleType(single ? ImageScaleType.NONE : ImageScaleType.NONE_SAFE)
                .cacheInMemory(true)
                .considerExifParams(true)
                .build();

        ((Reddit) activity.getApplication())
                .getImageLoader()
                .loadImage(url, options, new SimpleImageLoadingListener() {
                    @Override
                    public void onLoadingComplete(@Nullable String imageUri, @Nullable View view, @Nullable Bitmap loadedImage) {
                        // Added null‐check to avoid the "Bitmap must not be null" crash
                        if (loadedImage == null) {
                            // Graceful fallback, e.g. hide progress or show a placeholder
                            size.setVisibility(View.GONE);
                            rootView.requireViewById(R.id.progress).setVisibility(View.GONE);
                            return;
                        }

                        size.setVisibility(View.GONE);
                        image.loader.setImage(ImageSource.bitmap(loadedImage));
                        rootView.requireViewById(R.id.progress).setVisibility(View.GONE);
                    }
                });
    }

    private void showFirstDialog() {
        runOnUiThread(() -> DialogUtil.showFirstDialog(AlbumPager.this));
    }

    /**
     * The low-quality variant of an Imgur url: Imgur serves {@code <hash>m|l|h.<ext>} beside the
     * original. Returns {@code url} unchanged when there is no extension to insert the suffix before,
     * since truncating at a missing dot would silently yield a prefix like "https://i".
     */
    static @Nullable String lowQualityUrl(final @Nullable String url) {
        if (url == null) {
            return null;
        }
        final int dot = url.lastIndexOf('.');
        if (dot < 0) {
            return url;
        }
        final String suffix = SettingValues.lqLow ? "m" : (SettingValues.lqMid ? "l" : "h");
        return url.substring(0, dot) + suffix + url.substring(dot);
    }

}
