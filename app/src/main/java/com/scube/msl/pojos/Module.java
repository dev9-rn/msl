package com.scube.msl.pojos;

import java.util.ArrayList;

/**
 * first level item
 */
public class Module {
    private String pName;
    private ArrayList<Questions> mSubCategoryList;

    public Module(String pName, ArrayList<Questions> mSubCategoryList) {
        super();
        this.pName = pName;
        this.mSubCategoryList = mSubCategoryList;
    }

    public String getpName() {
        return pName;
    }

    public void setpName(String pName) {
        this.pName = pName;
    }

    public ArrayList<Questions> getmSubCategoryList() {
        return mSubCategoryList;
    }

    public void setmSubCategoryList(ArrayList<Questions> mSubCategoryList) {
        this.mSubCategoryList = mSubCategoryList;
    }

    /**
     * second level item
     */
    public static class Questions {
        private String pSubCatName;
        private ArrayList<Answers> mItemListArray;

        public Questions(String pSubCatName,
                         ArrayList<Answers> mItemListArray) {
            super();
            this.pSubCatName = pSubCatName;
            this.mItemListArray = mItemListArray;
        }

        public String getpSubCatName() {
            return pSubCatName;
        }

        public void setpSubCatName(String pSubCatName) {
            this.pSubCatName = pSubCatName;
        }

        public ArrayList<Answers> getmItemListArray() {
            return mItemListArray;
        }

        public void setmItemListArray(ArrayList<Answers> mItemListArray) {
            this.mItemListArray = mItemListArray;
        }

        /**
         * third level item
         */
        public static class Answers {
            private String itemName;
            private int img;

            public Answers(String itemName) {
                super();
                this.itemName = itemName;
            }

            public Answers(int img) {
                this.img = img;
            }

            public String getItemName() {
                return itemName;
            }

            public void setItemName(String itemName) {
                this.itemName = itemName;
            }
        }
    }
}
