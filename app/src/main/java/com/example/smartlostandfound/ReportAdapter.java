
package com.example.smartlostandfound;

import android.content.ActivityNotFoundException;
import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.PopupMenu;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;

import java.util.ArrayList;

public class ReportAdapter extends BaseAdapter {

    private final Context context;
    private final ArrayList<String> itemNames;
    private final ArrayList<String> categories;
    private final ArrayList<String> descriptions;
    private final ArrayList<String> locations;
    private final ArrayList<String> dates;
    private final ArrayList<String> imagePaths;
    private final ArrayList<String> ownerEmails;

    public ReportAdapter(
            Context context,
            ArrayList<String> itemNames,
            ArrayList<String> categories,
            ArrayList<String> descriptions,
            ArrayList<String> locations,
            ArrayList<String> dates,
            ArrayList<String> imagePaths,
            ArrayList<String> ownerEmails) {

        this.context = context;
        this.itemNames = itemNames;
        this.categories = categories;
        this.descriptions = descriptions;
        this.locations = locations;
        this.dates = dates;
        this.imagePaths = imagePaths;
        this.ownerEmails = ownerEmails;
    }

    @Override
    public int getCount() {
        return itemNames.size();
    }

    @Override
    public Object getItem(int position) {
        return itemNames.get(position);
    }

    @Override
    public long getItemId(int position) {
        return position;
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {

        ViewHolder holder;

        if (convertView == null) {

            convertView = LayoutInflater.from(context)
                    .inflate(R.layout.item_report, parent, false);

            holder = new ViewHolder();

            holder.ivItemPhoto =
                    convertView.findViewById(R.id.ivItemPhoto);

            holder.tvName =
                    convertView.findViewById(R.id.tvItemName);

            holder.tvCategory =
                    convertView.findViewById(R.id.tvItemCategory);

            holder.tvDescription =
                    convertView.findViewById(R.id.tvItemDescription);

            holder.tvLocation =
                    convertView.findViewById(R.id.tvItemLocation);

            holder.tvDate =
                    convertView.findViewById(R.id.tvItemDate);

            holder.tvOwnerEmail =
                    convertView.findViewById(R.id.tvOwnerEmail);

            holder.btnContactOwner =
                    convertView.findViewById(R.id.btnContactOwner);

            holder.btnMore =
                    convertView.findViewById(R.id.btnMore);

            convertView.setTag(holder);

        } else {

            holder = (ViewHolder) convertView.getTag();
        }

        String name = itemNames.get(position);
        String category = categories.get(position);
        String description = descriptions.get(position);
        String location = locations.get(position);
        String date = dates.get(position);
        String email = ownerEmails.get(position);

        // Display item information
        holder.tvName.setText(name);
        holder.tvCategory.setText("Category: " + category);
        holder.tvDescription.setText(description);
        holder.tvLocation.setText("Location: " + location);
        holder.tvDate.setText("Date: " + date);
        holder.tvOwnerEmail.setText("Email: " + email);

        // Display item photo
        holder.ivItemPhoto.setImageDrawable(null);
        holder.ivItemPhoto.setVisibility(View.GONE);

        String imagePath = "";

        if (position < imagePaths.size()) {
            imagePath = imagePaths.get(position);
        }

        if (imagePath != null && !imagePath.trim().isEmpty()) {

            BitmapFactory.Options options =
                    new BitmapFactory.Options();

            options.inSampleSize = 2;

            Bitmap bitmap =
                    BitmapFactory.decodeFile(imagePath, options);

            if (bitmap != null) {

                holder.ivItemPhoto.setImageBitmap(bitmap);
                holder.ivItemPhoto.setVisibility(View.VISIBLE);
            }
        }

        // Contact Owner
        holder.btnContactOwner.setOnClickListener(v ->
                contactOwner(email, name)
        );

        // Popup Menu
        holder.btnMore.setOnClickListener(v -> {

            PopupMenu popupMenu = new PopupMenu(context, v);

            popupMenu.getMenu().add("View Details");
            popupMenu.getMenu().add("Share Item");

            popupMenu.setOnMenuItemClickListener(menuItem -> {

                String selectedOption =
                        menuItem.getTitle().toString();

                if (selectedOption.equals("View Details")) {

                    showItemDetails(
                            name, category, description,
                            location, date, email
                    );

                } else if (selectedOption.equals("Share Item")) {

                    shareItem(
                            name, category, description,
                            location, date, email
                    );
                }

                return true;
            });

            popupMenu.show();
        });

        return convertView;
    }

    // Contact owner through email app
    private void contactOwner(String email, String itemName) {

        if (email == null || email.trim().isEmpty()) {

            Toast.makeText(
                    context,
                    "Owner email is not available!",
                    Toast.LENGTH_SHORT
            ).show();

            return;
        }

        Intent emailIntent = new Intent(Intent.ACTION_SENDTO);

        emailIntent.setData(
                Uri.fromParts("mailto", email.trim(), null)
        );

        emailIntent.putExtra(
                Intent.EXTRA_SUBJECT,
                "Regarding: " + itemName
        );

        try {

            context.startActivity(emailIntent);

        } catch (ActivityNotFoundException e) {

            Toast.makeText(
                    context,
                    "No email app is available on this device.",
                    Toast.LENGTH_LONG
            ).show();
        }
    }

    // Show complete item details
    private void showItemDetails(
            String name,
            String category,
            String description,
            String location,
            String date,
            String email) {

        String details =
                "Item Name: " + name +
                        "\n\nCategory: " + category +
                        "\n\nDescription: " + description +
                        "\n\nLocation: " + location +
                        "\n\nDate: " + date +
                        "\n\nOwner Email: " + email;

        new AlertDialog.Builder(context)
                .setTitle("Item Details")
                .setMessage(details)
                .setPositiveButton("OK", null)
                .show();
    }

    // Share item using Android share menu
    private void shareItem(
            String name,
            String category,
            String description,
            String location,
            String date,
            String email) {

        String shareText =
                "Smart Lost & Found Item\n\n" +
                        "Item Name: " + name +
                        "\nCategory: " + category +
                        "\nDescription: " + description +
                        "\nLocation: " + location +
                        "\nDate: " + date +
                        "\nOwner Email: " + email;

        Intent shareIntent = new Intent(Intent.ACTION_SEND);
        shareIntent.setType("text/plain");
        shareIntent.putExtra(Intent.EXTRA_TEXT, shareText);

        context.startActivity(
                Intent.createChooser(shareIntent, "Share Item")
        );
    }

    static class ViewHolder {

        ImageView ivItemPhoto;

        TextView tvName, tvCategory, tvDescription;
        TextView tvLocation, tvDate, tvOwnerEmail;

        Button btnMore, btnContactOwner;
    }

    public interface ReportAdapterListener {
        void onMoreClick(int position, View anchor);
    }
}
