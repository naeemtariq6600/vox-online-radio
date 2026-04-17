package com.wlc.radioapp.layyahfm.adapter.home;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.nemosofts.material.EnchantedViewPager;
import androidx.nemosofts.material.EnchantedViewPagerAdapter;

import com.squareup.picasso.Picasso;

import java.util.List;

import com.wlc.radioapp.layyahfm.R;
import com.wlc.radioapp.layyahfm.activity.RadioByActivity;
import com.wlc.radioapp.layyahfm.interfaces.InterAdListener;
import com.wlc.radioapp.layyahfm.item.ItemHomeSlider;
import com.wlc.radioapp.layyahfm.utils.LoadColor;
import com.wlc.radioapp.layyahfm.utils.helper.Helper;

public class HomePagerAdapter extends EnchantedViewPagerAdapter {

    private final Context mContext;
    private final LayoutInflater inflater;
    private final List<ItemHomeSlider> arrayList;
    private final Helper helper;

    public HomePagerAdapter(Context context,
                            List<ItemHomeSlider> arrayList) {
        super(arrayList);
        mContext = context;
        inflater = LayoutInflater.from(context);
        this.arrayList = arrayList;
        helper = new Helper(context, interAdListener);
    }

    @NonNull
    @Override
    public Object instantiateItem(@NonNull ViewGroup container, final int position) {
        View mCurrentView = inflater.inflate(R.layout.item_home_banner, container, false);

        TextView title = mCurrentView.findViewById(R.id.tv_home_banner);
        TextView desc = mCurrentView.findViewById(R.id.tv_home_banner_desc);
        ImageView banner = mCurrentView.findViewById(R.id.iv_home_banner);
        View gradient = mCurrentView.findViewById(R.id.view_home_banner);

        title.setText(arrayList.get(position).title());
        desc.setText(arrayList.get(position).info());

        Picasso.get()
                .load(arrayList.get(position).image())
                .placeholder(R.drawable.material_design_default)
                .error(R.drawable.material_design_default)
                .into(banner);

        new LoadColor(gradient).execute(arrayList.get(position).image());

        mCurrentView.setOnClickListener(v -> helper.showInterAd(position, ""));
        mCurrentView.setTag(EnchantedViewPager.ENCHANTED_VIEWPAGER_POSITION + position);
        container.addView(mCurrentView);
        return mCurrentView;
    }

    @Override
    public boolean isViewFromObject(@NonNull View view, @NonNull Object object) {
        return view == object;
    }

    @Override
    public void destroyItem(@NonNull ViewGroup container, int position, @NonNull Object object) {
        container.removeView((View) object);
    }

    @Override
    public int getItemPosition(@NonNull Object object) {
        return POSITION_NONE;
    }

    @Override
    public int getCount() {
        return arrayList.size();
    }

    InterAdListener interAdListener = (position, type) -> startRadioByActivity(position);

    private void startRadioByActivity(int position) {
        Intent intent = new Intent(mContext, RadioByActivity.class);
        intent.putExtra("type", mContext.getString(R.string.banner));
        intent.putExtra("id", arrayList.get(position).bid());
        intent.putExtra("name", arrayList.get(position).title());
        mContext.startActivity(intent);
    }
}