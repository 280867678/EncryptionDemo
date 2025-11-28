package com.example.encryption;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import android.annotation.SuppressLint;
import android.app.ProgressDialog;
import android.database.Cursor;
import android.graphics.BitmapFactory;
import android.os.AsyncTask;
import android.os.Bundle;

import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.os.Environment;
import android.provider.OpenableColumns;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.FileProvider;
import androidx.documentfile.provider.DocumentFile;

import com.mobile.ffmpeg.util.FFmpegAsyncUtils;
import com.mobile.ffmpeg.util.FFmpegExecuteCallback;
import com.molihuan.pathselector.PathSelector;
import com.molihuan.pathselector.entity.FileBean;
import com.molihuan.pathselector.fragment.BasePathSelectFragment;
import com.molihuan.pathselector.listener.CommonItemListener;
import com.molihuan.pathselector.utils.MConstants;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.lang.ref.WeakReference;
import java.security.spec.AlgorithmParameterSpec;
import java.util.List;

import javax.crypto.Cipher;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.SecretKeySpec;

public class MainActivity extends AppCompatActivity {
    private static final String TAG = "ImageEncryptor";
    private static final int REQUEST_SELECT_IMAGE = 1;
    private static final int REQUEST_SELECT_OUTPUT_DIR = 2;

    private Button btnSelectImage, btnSelectOutput, btnEncrypt, btnqie, player, btnffmpeg, btn_xore,btn_xord;
    private EditText etKey, etIv, input_video, output_video, input_cmd, input_url, input_pic, output_pic, input_xor, input_xor_key;
    private TextView tvStatus;
    private ProgressBar progressBar;

    private File selectedImageUri;
    private File outputDirectory;
    private final String ALGORITHM = "AES/CFB/NoPadding";
    private ProgressDialog progressDialog;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        initViews();
        setupClickListeners();
    }

    private void initViews() {
        btnSelectImage = findViewById(R.id.btnSelectImage);
        btnSelectOutput = findViewById(R.id.btnSelectOutput);
        btnEncrypt = findViewById(R.id.btnEncrypt);
        player = findViewById(R.id.player);
        btnqie = findViewById(R.id.btnqie);
        etKey = findViewById(R.id.etKey);
        etIv = findViewById(R.id.etIv);
        tvStatus = findViewById(R.id.tvStatus);
        progressBar = findViewById(R.id.progressBar);

        input_video = findViewById(R.id.input_video);
        output_video = findViewById(R.id.output_video);
        input_cmd = findViewById(R.id.input_cmd);
        input_url = findViewById(R.id.input_url);
        btnffmpeg = findViewById(R.id.btnffmpeg);
        input_pic = findViewById(R.id.input_pic);
        output_pic = findViewById(R.id.output_pic);
        input_xor = findViewById(R.id.input_xortext);
        input_xor_key = findViewById(R.id.input_xor_key);
        btn_xore = findViewById(R.id.btn_xor_e);
        btn_xord = findViewById(R.id.btn_xor_d);
        // 设置默认密钥和IV（仅用于测试，实际应用中应该使用安全的密钥）
        etKey.setText("1234567890123456");
        etIv.setText("abcdefghijklmnop");


//        ImageEncryptor encryptor = ImageEncryptor.getInstance();
//        etIv.setText(new String(encryptor.generateIV()));

    }

    private void setupClickListeners() {
        btnSelectImage.setOnClickListener(v -> selectImage());
        btnSelectOutput.setOnClickListener(v -> selectOutputDirectory());
        btnEncrypt.setOnClickListener(v -> encryptImage());
        btnqie.setOnClickListener(v -> qieVideo());
        player.setOnClickListener(v -> playM3U8());
        btnffmpeg.setOnClickListener(v -> runffmpeg());
        btn_xore.setOnClickListener(v -> xorencrypto());
        btn_xord.setOnClickListener(v -> xordecryptor());
    }

    private void xorencrypto() {
        String key = input_xor_key.getText().toString().trim();
        String inputxor = input_xor.getText().toString().trim();
        tvStatus.setText(XorEncryption.xorCode(inputxor));
    }
    private void xordecryptor() {
        String key = input_xor_key.getText().toString().trim();
        String inputxor = input_xor.getText().toString().trim();
        tvStatus.setText(XorEncryption.xorCode(inputxor));

        Log.e("xordecryptor:",inputxor);

    }

    private void selectImage() {
//        Intent intent = new Intent(Intent.ACTION_GET_CONTENT);
//        intent.setType("image/*");
//        intent.addCategory(Intent.CATEGORY_OPENABLE);
//        startActivityForResult(intent, REQUEST_SELECT_IMAGE);


        //如果没有权限会自动申请权限
        PathSelector.build(this, MConstants.BUILD_DIALOG)//Dialog构建方式
                .setMorePopupItemListeners(
                        new CommonItemListener("OK") {
                            @Override
                            public boolean onClick(View v, TextView tv, List<FileBean> selectedFiles, String currentPath, BasePathSelectFragment pathSelectFragment) {

                                /**取消dialog弹窗
                                 * pathSelectFragment.close();
                                 */

                                StringBuilder builder = new StringBuilder();
//                                builder.append("you selected:\n");
                                for (FileBean fileBean : selectedFiles) {
                                    builder.append(fileBean.getPath() + "\n");
                                }
//                                Mtools.toast(builder.toString());
//                                selectedImageUri = new File(builder.toString());
//                                Log.e("onActivityResult:","outputDirectory:"+outputDirectory);
//                                tvStatus.setText("状态：输出目录: " + outputDirectory.getName());

                                selectedImageUri = new File(builder.toString());
                                Log.e("onActivityResult:", "selectedImageUri:" + selectedImageUri.toString());
                                tvStatus.setText("状态：已选择图片" + selectedImageUri.toString());
                                updateEncryptButtonState();

                                pathSelectFragment.close();
                                return true;
                            }
                        }
                )
                .show();//开始构建


    }

    private void selectOutputDirectory() {
//        Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT_TREE);
//        startActivityForResult(intent, REQUEST_SELECT_OUTPUT_DIR);


        //如果没有权限会自动申请权限
        PathSelector.build(this, MConstants.BUILD_DIALOG)//Dialog构建方式
                .setMorePopupItemListeners(
                        new CommonItemListener("OK") {
                            @Override
                            public boolean onClick(View v, TextView tv, List<FileBean> selectedFiles, String currentPath, BasePathSelectFragment pathSelectFragment) {

                                /**取消dialog弹窗
                                 * pathSelectFragment.close();
                                 */

                                StringBuilder builder = new StringBuilder();
//                                builder.append("you selected:\n");
                                for (FileBean fileBean : selectedFiles) {
                                    builder.append(fileBean.getPath() + "\n");
                                }
//                                Mtools.toast(builder.toString());
                                outputDirectory = new File(builder.toString());
                                Log.e("onActivityResult:", "selectOutputDirectory:" + outputDirectory.toString());
                                tvStatus.setText("状态：输出目录: " + outputDirectory.getName());
                                updateEncryptButtonState();
                                pathSelectFragment.close();
                                return true;
                            }
                        }
                )
                .show();//开始构建


    }

//    @Override
//    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
//        super.onActivityResult(requestCode, resultCode, data);
//
//        if (resultCode == Activity.RESULT_OK) {
//            if (requestCode == REQUEST_SELECT_IMAGE && data != null) {
//                selectedImageUri = data.getData();
//                Log.e("onActivityResult:","selectedImageUri:"+selectedImageUri);
//                tvStatus.setText("状态：已选择图片");
//                updateEncryptButtonState();
//            } else if (requestCode == REQUEST_SELECT_OUTPUT_DIR && data != null) {
////                Uri treeUri = data.getData();
////                outputDirectory = getDirectoryFromTreeUri(treeUri);
////                Log.e("onActivityResult:","outputDirectory:"+outputDirectory);
////                tvStatus.setText("状态：输出目录: " + outputDirectory.getName());
////                updateEncryptButtonState();
//            }
//        }
//    }

//    @SuppressLint("LongLogTag")
//    private File getDirectoryFromTreeUri(Uri treeUri) {
//        try {
//            // 使用DocumentFile来获取目录路径
//            DocumentFile documentFile =
//                    DocumentFile.fromTreeUri(this, treeUri);
//            if (documentFile != null && documentFile.exists()) {
//                // 对于外部存储目录，我们可以尝试直接获取路径
//                String path = documentFile.getUri().getPath();
//
//                Log.e("getDirectoryFromTreeUri path:",path);
//                if (path != null && path.contains(":")) {
//                    path = path.substring(path.indexOf(":")+1 );
//                    Log.e("getDirectoryFromTreeUri  path2:",path);
//                    Log.e("getDirectoryFromTreeUri:",new File(Environment.getExternalStorageDirectory(), path).toString());
//
//                    return new File(Environment.getExternalStorageDirectory(), path);
//                }
//            }
//        } catch (Exception e) {
//            Log.e(TAG, "Error getting directory from URI", e);
//        }
//        return Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS);
//    }

    private void updateEncryptButtonState() {
        boolean isReady = selectedImageUri != null && outputDirectory != null;
        btnEncrypt.setEnabled(isReady);
    }

    private void encryptImage() {
        String key = etKey.getText().toString().trim();
        String iv = etIv.getText().toString().trim();

        String inputpic = input_pic.getText().toString().trim();
        String outputpic = output_pic.getText().toString().trim();


        if (key.length() != 16 && key.length() != 24 && key.length() != 32) {
            Toast.makeText(this, "密钥长度必须为16、24或32字符", Toast.LENGTH_SHORT).show();
            return;
        }

        if (iv.length() != 16) {
            Toast.makeText(this, "IV向量长度必须为16字符", Toast.LENGTH_SHORT).show();
            return;
        }

        if (inputpic != null && inputpic != "" && outputpic != null && outputpic != "") {
            Toast.makeText(this, "加密图片路径为空！", Toast.LENGTH_SHORT).show();
            return;
        }


        progressBar.setVisibility(View.VISIBLE);
        tvStatus.setText("状态：加密中...");

//        new Thread(() -> {
//            try {
//                boolean success = performEncryption(key, iv);
//                runOnUiThread(() -> {
//                    progressBar.setVisibility(View.GONE);
//                    if (success) {
//                        tvStatus.setText("状态：加密成功！");
//                        Toast.makeText(MainActivity.this, "图片加密成功", Toast.LENGTH_SHORT).show();
//                    } else {
//                        tvStatus.setText("状态：加密失败");
//                        Toast.makeText(MainActivity.this, "加密失败", Toast.LENGTH_SHORT).show();
//                    }
//                });
//            } catch (Exception e) {
//                Log.e(TAG, "Encryption error", e);
//                runOnUiThread(() -> {
//                    progressBar.setVisibility(View.GONE);
//                    tvStatus.setText("状态：加密出错");
//                    Toast.makeText(MainActivity.this, "加密出错: " + e.getMessage(), Toast.LENGTH_SHORT).show();
//                });
//            }
//        }).start();


        // 在后台线程执行加密
        new EncryptionTask(this).execute();
    }

//    private boolean performEncryption(String key, String iv) {
//        FileInputStream inputStream = null;
//        FileOutputStream outputStream = null;
//
//
//        Log.e("performEncryption:","selectedImageUri:"+selectedImageUri);
//        Log.e("performEncryption:","outputDirectory:"+outputDirectory.toString());
//        Log.e("performEncryption:","selectedImageUri:"+selectedImageUri);
//
//        try {
//            // 获取输入流
//            InputStream is = getContentResolver().openInputStream(selectedImageUri);
//            if (is == null) {
//                Log.e(TAG, "无法打开输入流");
//                return false;
//            }
//
//            // 创建输出文件
//            String originalFileName = getFileName(selectedImageUri);
//            String encryptedFileName = "encrypted_" + originalFileName;
//            File outputFile = new File(outputDirectory, encryptedFileName);
//
//            // 初始化AES加密器
//            SecretKeySpec secretKeySpec = new SecretKeySpec(key.getBytes(), "AES");
//            AlgorithmParameterSpec paramSpec = new IvParameterSpec(iv.getBytes());
//            Cipher cipher = Cipher.getInstance(ALGORITHM);
//            cipher.init(Cipher.ENCRYPT_MODE, secretKeySpec, paramSpec);
//
//            // 读取输入文件并加密
//            byte[] inputBuffer = new byte[8192];
//            int bytesRead;
//
//            outputStream = new FileOutputStream(outputFile);
//
//            while ((bytesRead = is.read(inputBuffer)) != -1) {
//                byte[] outputBuffer = cipher.update(inputBuffer, 0, bytesRead);
//                if (outputBuffer != null) {
//                    outputStream.write(outputBuffer);
//                }
//            }
//
//            // 处理最后的块
//            byte[] outputBuffer = cipher.doFinal();
//            if (outputBuffer != null) {
//                outputStream.write(outputBuffer);
//            }
//
//            // 关闭流
//            is.close();
//            outputStream.close();
//
//            Log.i(TAG, "加密成功，文件保存至: " + outputFile.getAbsolutePath());
//            return true;
//
//        } catch (Exception e) {
//            Log.e(TAG, "加密过程出错", e);
//            return false;
//        } finally {
//            try {
//                if (inputStream != null) inputStream.close();
//                if (outputStream != null) outputStream.close();
//            } catch (Exception e) {
//                Log.e(TAG, "关闭流时出错", e);
//            }
//        }
//    }

    private int encryptAllImagesInMT2Folder(String key, String iv) {
        int successCount = 0;
        ImageEncryptor encryptor = ImageEncryptor.getInstance();

        // 示例文件路径
//        File sourceImage = new File("/storage/emulated/0/DCIM/Camera/Img_20251102_194239.jpg");
//        File encryptedImage = new File("/storage/emulated/0/mt2/document/encrypto_Img_20251102_194239.jpg");
//        File decryptedImage = new File("/path/to/decrypted/image.jpg");

        String inputpic = input_pic.getText().toString().trim();
        String outputpic = output_pic.getText().toString().trim();

        File sourceImage = new File(inputpic);
        File encryptedImage = new File(outputpic);

        boolean ispic = encryptor.isValidImage(inputpic);
        if (ispic) {
            boolean encryptSuccess = encryptor.encryptImageFile(sourceImage, encryptedImage, key, iv);
            if (encryptSuccess) {
                return 1;
            }
        }


        // 获取MT2文件夹下所有文件
        File[] files = sourceImage.listFiles();
        if (files == null || files.length == 0) {
            Log.w(TAG, "MT2文件夹为空: " + sourceImage.toString());
            return 0;
        }

        Log.i(TAG, "开始加密MT2文件夹中的图片，文件数量: " + files.length);
        try {
            for (File file : files) {
                if (file.isFile() && isImageFile(file)) {
                    String originalName = file.getName();
                    String encryptedName = getEncryptedFileName(originalName);
                    File encryptedFile = new File(encryptedImage, encryptedName);

                    if (encryptor.encryptImageFile(file, encryptedFile, key, iv)) {
                        successCount++;
                        Log.i(TAG, "加密成功: " + originalName + " -> " + encryptedName);
                    } else {
                        Log.e(TAG, "加密失败: " + originalName);
                    }
                }
            }
            Log.i(TAG, "加密完成，成功: " + successCount + "/" + files.length);
        } catch (Exception e) {
            Log.e(TAG, "加密过程发生异常", e);
        }


        // 加密图片
//        boolean encryptSuccess = encryptor.encryptImageFile(sourceImage, encryptedImage);
        return successCount;


//        InputStream inputStream = null;
//        FileOutputStream outputStream = null;
//
//        try {
//            // 获取输入流
//            inputStream = new FileInputStream("/storage/emulated/0/DCIM/Camera/IMG_20240622_222952.jpg");
//            if (inputStream == null) {
//                Log.e(TAG, "无法打开输入流");
//                return false;
//            }
//
//            // 创建输出文件 - 修复路径问题
//            String originalFileName = getFileName(new File("/storage/emulated/0/DCIM/Camera/IMG_20240622_222952.jpg"));
//            String encryptedFileName = "encrypted_" + (originalFileName != null ? originalFileName : "image.jpg");
//            File outputFile = new File("/storage/emulated/0/mt2/document/", encryptedFileName);
//
//            // 确保目录存在 - 添加详细的目录创建检查
//            Log.d(TAG, "输出目录路径: " + outputDirectory.getAbsolutePath());
//            Log.d(TAG, "输出文件路径: " + outputFile.getAbsolutePath());
//
//            if (!outputDirectory.exists()) {
//                Log.d(TAG, "尝试创建目录: " + outputDirectory.getAbsolutePath());
//                boolean dirCreated = outputDirectory.mkdirs();
//                if (!dirCreated) {
//                    Log.e(TAG, "目录创建失败: " + outputDirectory.getAbsolutePath());
//                    // 尝试使用备用目录
//                    outputDirectory = getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS);
//                    outputFile = new File(outputDirectory, encryptedFileName);
//                    Log.d(TAG, "使用备用目录: " + outputFile.getAbsolutePath());
//                }
//            }
//
//            // 再次检查目录是否存在
//            if (!outputDirectory.exists()) {
//                Log.e(TAG, "输出目录仍然不存在: " + outputDirectory.getAbsolutePath());
//                return false;
//            }
//
//            // 检查目录是否可写
//            if (!outputDirectory.canWrite()) {
//                Log.e(TAG, "输出目录不可写: " + outputDirectory.getAbsolutePath());
//                return false;
//            }
//
//            // 初始化AES加密器
//            SecretKeySpec secretKeySpec = new SecretKeySpec(key.getBytes("UTF-8"), "AES");
//            AlgorithmParameterSpec paramSpec = new IvParameterSpec(iv.getBytes("UTF-8"));
//            Cipher cipher = Cipher.getInstance(ALGORITHM);
//            cipher.init(Cipher.ENCRYPT_MODE, secretKeySpec, paramSpec);
//
//            // 读取输入文件并加密
//            outputStream = new FileOutputStream(outputFile);
//            byte[] inputBuffer = new byte[8192];
//            int bytesRead;
//
//            while ((bytesRead = inputStream.read(inputBuffer)) != -1) {
//                byte[] outputBuffer = cipher.update(inputBuffer, 0, bytesRead);
//                if (outputBuffer != null) {
//                    outputStream.write(outputBuffer);
//                }
//            }
//
//            // 处理最后的块
//            byte[] outputBuffer = cipher.doFinal();
//            if (outputBuffer != null) {
//                outputStream.write(outputBuffer);
//            }
//
//            outputStream.flush();
//
//            Log.i(TAG, "加密成功，文件保存至: " + outputFile.getAbsolutePath());
//            Log.i(TAG, "文件大小: " + outputFile.length() + " bytes");
//            return true;
//
//        } catch (Exception e) {
//            Log.e(TAG, "加密过程出错", e);
//            Log.e(TAG, "错误详情 - selectedImageUri:" + selectedImageUri);
//            Log.e(TAG, "错误详情 - outputDirectory:" + outputDirectory.getAbsolutePath());
//            return false;
//        } finally {
//            try {
//                if (inputStream != null) inputStream.close();
//                if (outputStream != null) outputStream.close();
//            } catch (Exception e) {
//                Log.e(TAG, "关闭流时出错", e);
//            }
//        }
    }


    // 支持的图片格式
    private static final String[] SUPPORTED_IMAGE_EXTENSIONS = {
            "jpg", "jpeg", "png", "bmp", "gif", "webp"
    };

    /**
     * 检查文件是否为图片
     */
    private boolean isImageFile(File file) {
        if (file == null || !file.exists()) {
            return false;
        }

        String fileName = file.getName().toLowerCase();
        for (String ext : SUPPORTED_IMAGE_EXTENSIONS) {
            if (fileName.endsWith("." + ext)) {
                return true;
            }
        }
        return false;
    }

    /**
     * 检查是否为有效图片文件
     */
    private boolean isValidImage(String filePath) {
        try {
            BitmapFactory.Options options = new BitmapFactory.Options();
            options.inJustDecodeBounds = true;
            BitmapFactory.decodeFile(filePath, options);
            return options.outMimeType != null;
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * 生成加密后的文件名
     */
    private String getEncryptedFileName(String originalName) {
        int dotIndex = originalName.lastIndexOf(".");
        if (dotIndex > 0) {
            String name = originalName.substring(0, dotIndex);
            String ext = originalName.substring(dotIndex + 1);
            return name + "_encrypted." + ext;
        }
        return originalName + "_encrypted";
    }


    private String getFileName(File uri) {
        String result = null;
//        if (uri.equals("content")) {
//            try (Cursor cursor = getContentResolver().query(uri, null, null, null, null)) {
//                if (cursor != null && cursor.moveToFirst()) {
//                    int index = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME);
//                    if (index != -1) {
//                        result = cursor.getString(index);
//                    }
//                }
//            } catch (Exception e) {
//                Log.e(TAG, "获取文件名出错", e);
//            }
//        }
//        if (result == null) {
//            result = uri.getPath();
//            int cut = result.lastIndexOf('/');
//            if (cut != -1) {
//                result = result.substring(cut + 1);
//            }
//        }
//        return result != null ? result : "encrypted_image.dat";
        return "encrypted_image.jpg";
    }


    private static class EncryptionTask extends AsyncTask<String, Integer, Integer> {
        private WeakReference<MainActivity> activityReference;

        EncryptionTask(MainActivity context) {
            activityReference = new WeakReference<>(context);
        }

        @Override
        protected void onPreExecute() {
            MainActivity activity = activityReference.get();
            if (activity != null) {
                activity.btnEncrypt.setEnabled(false);
                activity.progressBar.setVisibility(ProgressBar.VISIBLE);
                activity.tvStatus.setText("开始加密图片...");
            }
        }

        @Override
        protected Integer doInBackground(String... paths) {
//            if (paths.length < 2) return 0;
//
//            String mt2Path = paths[0];
//            String encryptedPath = paths[1];

            MainActivity activity = activityReference.get();
            if (activity == null) return 0;

            return activity.encryptAllImagesInMT2Folder(activity.etKey.getText().toString(), activity.etIv.getText().toString());
        }

        @Override
        protected void onPostExecute(Integer result) {
            MainActivity activity = activityReference.get();
            if (activity != null) {
                activity.btnEncrypt.setEnabled(true);
                activity.progressBar.setVisibility(ProgressBar.INVISIBLE);
                activity.tvStatus.setText("加密完成，成功加密 " + result + " 个文件");

                Toast.makeText(activity,
                        "成功加密 " + result + " 个图片文件",
                        Toast.LENGTH_LONG).show();
            }
        }
    }


    private void qieVideo() {
        String inputPath = input_video.getText().toString().trim();
        String outputPath = output_video.getText().toString().trim();
        if (inputPath != null && inputPath != "" && outputPath != null && outputPath != "") {


            HLSConverter hlsConverter = new HLSConverter(this);

            // 配置HLS参数
            HLSConfig config = new HLSConfig();
            config.setSegmentDuration(10);
            config.setWidth(1280);
            config.setHeight(720);
            config.setVideoBitrate(150);
            config.setAudioBitrate(128);

            // 输入输出路径
//        String inputPath = "/storage/emulated/0/video.mp4";
//        String outputPath = "/storage/emulated/0/mt2" + "/hls_output";

            // 创建输出目录
            File outputDir = new File(outputPath);
            if (!outputDir.exists()) {
                outputDir.mkdirs();
            }

            // 显示进度对话框
            progressDialog = new ProgressDialog(this);
            progressDialog.setMessage("正在转换视频...");
            progressDialog.setCancelable(false);
            progressDialog.show();

            String ffmpegCommand = hlsConverter.buildFFmpegCommand(inputPath, outputPath, config);
            Log.e("要执行“ffmpeg -version”命令：", ffmpegCommand);

//        etIv.setText(ffmpegCommand);


            // 要执行“ffmpeg -version”命令
//
            EncryptedHLSConverter encryptedConverter = new EncryptedHLSConverter(this);
            // 1. 生成加密密钥
            HLSEncryptionHelper.EncryptionKeys keys =
                    HLSEncryptionHelper.generateEncryptionKeys(outputPath);

            // 2. 创建密钥信息文件
            String keyInfoContent = encryptedConverter.createKeyInfoFile(keys, outputPath);
            String[] cmd = new String[]{"-i", inputPath,
                    "-c:v", "libx264",
                    "-c:a", "aac",
//                "-profile:v baseline",
//                "-level 3.0",
                    "-start_number", "0",
                    "-hls_time", "10",
                    "-hls_list_size", "0",
                    "-f", "hls",
//                "-s", "1280x720",
//                "-b:v", "1500k",
//                "-b:a", "1280k",
                    "-hls_segment_filename", outputPath + "/%03d.ts",
                    "-hls_key_info_file", outputPath + "/%03d.ts",
                    "-hls_key_info_file", keyInfoContent,
//                "-force_key_frames \"expr:gte(t,n_forced*"+")\"",
//                String.valueOf(config.getSegmentDuration()),
                    "-g", String.valueOf(config.getSegmentDuration() * 30),
                    outputPath+"/index.m3u8"

            };

            StringBuilder command = new StringBuilder();
            for (String str : cmd) {
                command.append(" " + str);
            }
            Log.e("", "---------------------------------------------------------------------------------------------------");
            Log.e("要执行“ffmpeg -version”命令2：", command.toString());


            // 3. 执行加密转换
            String commands = encryptedConverter.buildEncryptedHLSCommand(inputPath, outputPath, config, keyInfoContent, keys);

            Log.i("EncryptedHLS", "Executing: " + commands);
            Log.e("", "---------------------------------------------------------------------------------------------------");
            Log.e("要执行“ffmpeg -version”命令3：", commands);


            FFmpegAsyncUtils asyncTask = new FFmpegAsyncUtils();

            asyncTask.setCallback(new FFmpegExecuteCallback() {

                @Override
                public void onFFmpegStart() {
                }

                @Override
                public void onFFmpegSucceed(@Nullable String executeOutput) {
                    if (progressDialog != null && progressDialog.isShowing()) {
                        progressDialog.dismiss();
                    }
                    Toast.makeText(MainActivity.this, "转换成功！", Toast.LENGTH_SHORT).show();
                    Log.i("MainActivity", "HLS files saved to: " + outputPath);

                    // 4. 生成加密的 M3U8 文件
                    encryptedConverter.generateEncryptedPlaylist(outputPath, keys, config);


                }

                @Override
                public void onFFmpegFailed(@Nullable String executeOutput) {
                    if (progressDialog != null && progressDialog.isShowing()) {
                        progressDialog.dismiss();
                    }
                    Toast.makeText(MainActivity.this, "转换失败: " + executeOutput, Toast.LENGTH_LONG).show();
                }

                @Override
                public void onFFmpegProgress(@Nullable Integer progress) {
//                fload mprogress = progress;//执行视频文件或语音文件时长
                    setTitle("转换进度：" + progress);
                }

                @Override
                public void onFFmpegCancel() {

                }
            });

            asyncTask.execute(cmd);


//        // 开始转换
//        hlsConverter.convertToHLS(inputPath, outputPath, config, new HLSConverter.HLSConversionListener() {
//            @Override
//            public void onSuccess(String outputPath) {
//                runOnUiThread(() -> {
//                    if (progressDialog != null && progressDialog.isShowing()) {
//                        progressDialog.dismiss();
//                    }
//                    Toast.makeText(MainActivity.this, "转换成功！", Toast.LENGTH_SHORT).show();
//                    Log.i("MainActivity", "HLS files saved to: " + outputPath);
//                });
//            }
//
//            @Override
//            public void onFailure(String error) {
//                runOnUiThread(() -> {
//                    if (progressDialog != null && progressDialog.isShowing()) {
//                        progressDialog.dismiss();
//                    }
//                    Toast.makeText(MainActivity.this, "转换失败: " + error, Toast.LENGTH_LONG).show();
//                });
//            }
//
//            @Override
//            public void onProgress(float progress) {
//                // 进度回调（如果需要显示详细进度）
//                setTitle("转换进度："+progress);
//            }
//        });
        } else {
            Toast.makeText(MainActivity.this, "输入或输出文件路径为空", Toast.LENGTH_LONG).show();
        }
    }


    private void runffmpeg() {
        String cmdstr = input_cmd.getText().toString().trim();
        if (cmdstr != null && cmdstr != "") {

            String[] cmd = cmdstr.split(" ");


            FFmpegAsyncUtils asyncTask = new FFmpegAsyncUtils();

            asyncTask.setCallback(new FFmpegExecuteCallback() {

                @Override
                public void onFFmpegStart() {
                }

                @Override
                public void onFFmpegSucceed(@Nullable String executeOutput) {
                    if (progressDialog != null && progressDialog.isShowing()) {
                        progressDialog.dismiss();
                    }
                    Toast.makeText(MainActivity.this, "runffmpeg成功！", Toast.LENGTH_SHORT).show();
                }

                @Override
                public void onFFmpegFailed(@Nullable String executeOutput) {
                    if (progressDialog != null && progressDialog.isShowing()) {
                        progressDialog.dismiss();
                    }
                    Toast.makeText(MainActivity.this, "转换失败: " + executeOutput, Toast.LENGTH_LONG).show();
                }

                @Override
                public void onFFmpegProgress(@Nullable Integer progress) {
//                fload mprogress = progress;//执行视频文件或语音文件时长
                    setTitle("ffmpeg进度：" + progress);
                }

                @Override
                public void onFFmpegCancel() {
                    if (progressDialog != null && progressDialog.isShowing()) {
                        progressDialog.dismiss();
                    }
                    Toast.makeText(MainActivity.this, "runffmpeg结束: ", Toast.LENGTH_LONG).show();
                }
            });

            asyncTask.execute(cmd);
        } else {
            Toast.makeText(MainActivity.this, "cmd命令为空", Toast.LENGTH_LONG).show();
        }
    }


    private void playM3U8() {
        String str = input_url.getText().toString().trim();
        Log.e("playM3U8-Url:",str);

        if (str != null && str != "") {
            Intent i = new Intent(this, PlayerActivity.class);
            i.putExtra("path", str);
            startActivity(i);
        } else {
            Toast.makeText(MainActivity.this, "url地址为空", Toast.LENGTH_LONG).show();
        }

    }

}